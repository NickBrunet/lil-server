from ursina import *
from map_generator import MapGenerator
import os, json, time
import numpy as np
import threading
from collections import deque

structure_queue = deque()
loading_thread = None


app = Ursina()
scale = 2

world_width = 11
world_height = 2
structure_library = {}
placed_entities = []

# === Load Structure Definitions ===
for filename in os.listdir("structures"):
	if filename.endswith(".json"):
		name = filename[:-5]
		with open(os.path.join("structures", filename)) as f:
			structure_library[name] = json.load(f)

# === Precompute Cube Mesh Data ===
cube_vertices = np.array([
	[-0.5,-0.5,-0.5], [0.5,-0.5,-0.5], [0.5,0.5,-0.5], [-0.5,0.5,-0.5],
	[0.5,-0.5,-0.5], [0.5,-0.5,0.5], [0.5,0.5,0.5], [0.5,0.5,-0.5],
	[0.5,-0.5,0.5], [-0.5,-0.5,0.5], [-0.5,0.5,0.5], [0.5,0.5,0.5],
	[-0.5,-0.5,0.5], [-0.5,-0.5,-0.5], [-0.5,0.5,-0.5], [-0.5,0.5,0.5],
	[-0.5,0.5,-0.5], [0.5,0.5,-0.5], [0.5,0.5,0.5], [-0.5,0.5,0.5],
	[-0.5,-0.5,0.5], [0.5,-0.5,0.5], [0.5,-0.5,-0.5], [-0.5,-0.5,-0.5]
])
cube_triangles = [
	0,1,2, 2,3,0, 4,5,6, 6,7,4,
	8,9,10, 10,11,8, 12,13,14, 14,15,12,
	16,17,18, 18,19,16, 20,21,22, 22,23,20
]
cube_uvs = [Vec2(0,0), Vec2(1,0), Vec2(1,1), Vec2(0,1)] * 6

def build_cached_structure_mesh(structure_data):
	verts, uvs, tris, colors = [], [], [], []
	index_offset = 0
	dx, dy, dz = len(structure_data[0][0]), len(structure_data[0]), len(structure_data)

	directions = {
		"top": (0, 1, 0),
		"bottom": (0, -1, 0),
		"left": (-1, 0, 0),
		"right": (1, 0, 0),
		"front": (0, 0, 1),
		"back": (0, 0, -1)
	}

	face_offsets = {
		"top": [16,17,18,19],
		"bottom": [20,21,22,23],
		"left": [12,13,14,15],
		"right": [4,5,6,7],
		"front": [8,9,10,11],
		"back": [0,1,2,3]
	}

	face_tris = [
		(0,1,2), (2,3,0)  # Triangles per face quad
	]

	for z in range(dz):
		for y in range(dy):
			for x in range(dx):
				color_data = structure_data[z][y][x]
				if color_data is None:
					continue

				r, g, b = color_data
				pos = np.array([x * scale, y * scale, z * scale])

				for face, (dx_f, dy_f, dz_f) in directions.items():
					nx, ny, nz = x + dx_f, y + dy_f, z + dz_f
					if not (0 <= nx < dx and 0 <= ny < dy and 0 <= nz < dz) or structure_data[nz][ny][nx] is None:
						indices = face_offsets[face]
						face_verts = [cube_vertices[i] * scale + pos for i in indices]
						verts.extend([Vec3(*v) for v in face_verts])
						uvs.extend(cube_uvs[:4])
						tris.extend([index_offset + i for tri in face_tris for i in tri])
						colors.extend([color.rgb(r, g, b)] * 4)
						index_offset += 4

	mesh = Mesh(vertices=verts, uvs=uvs, triangles=tris, colors=colors, mode='triangle')
	mesh.generate()
	return mesh



def clear_scene():
	global placed_entities
	for e in placed_entities:
		destroy(e)
	placed_entities = []

# === Cache All Structures ===
structure_mesh_cache = {}
for name, data in structure_library.items():
	structure_mesh_cache[name] = build_cached_structure_mesh(data)


def generate_world():
	# Inside generate_world
	clear_scene()
	start_time = time.perf_counter()
	progress_text.text = "Generating..."

	gen = MapGenerator(size=world_width, max_height=world_height)
	world = gen.generate()

	# Merged mesh data
	merged_vertices = []
	merged_uvs = []
	merged_tris = []
	merged_colors = []
	vertex_offset = 0
	structure_count = 0

	for chunk in world:
		x, z = chunk["pos"]
		for y, structure_name in enumerate(chunk["layers"]):
			if not structure_name or structure_name not in structure_mesh_cache:
				continue

			rotation = chunk["rotations"][y]
			base_offset = Vec3(x * 10 * scale, y * 10 * scale, z * 10 * scale)
			pos_offset = adjust_offset_for_rotation(base_offset, rotation, structure_size=10 * scale)

			mesh = structure_mesh_cache[structure_name]

			# Mesh center is used for correct rotation around the local origin
			center = mesh.bounds.center if hasattr(mesh, 'bounds') else Vec3(0, 0, 0)

			for v in mesh.vertices:
				local = v - center
				rotated = apply_rotation(local, rotation)
				merged_vertices.append(rotated + center + pos_offset)

			merged_uvs.extend(mesh.uvs)
			merged_colors.extend(mesh.colors)
			merged_tris.extend([t + vertex_offset for t in mesh.triangles])
			vertex_offset += len(mesh.vertices)
			structure_count += 1


	# Build and display merged mesh
	combined_mesh = Mesh(
		vertices=merged_vertices,
		uvs=merged_uvs,
		triangles=merged_tris,
		colors=merged_colors,
		mode='triangle'
	)
	combined_mesh.generate()
	entity = Entity(model=combined_mesh)
	placed_entities.append(entity)

	# Display build info
	duration = time.perf_counter() - start_time
	block_count_text.text = f"Structures: {structure_count} | Time: {duration:.2f}s"
	progress_text.text = ""

	# === Center the camera over the map ===
	map_center_x = world_width * 10 * scale / 2
	map_center_z = world_width * 10 * scale / 2
	camera_height = world_height * 10 * scale * 2

	editor_camera = EditorCamera()
	editor_camera.position = Vec3(map_center_x, camera_height, map_center_z + 10)
	editor_camera.movement_speed = 100  # or 50, or whatever feels right
	editor_camera.shift_multiplier = 100
	editor_camera.look_at(Vec3(map_center_x, 0, map_center_z))

def apply_rotation(vec, degrees):
	# Rotate around Y axis only
	rad = math.radians(degrees)
	sin_r = math.sin(rad)
	cos_r = math.cos(rad)
	
	x = vec.x
	z = vec.z
	
	# Y stays the same
	return Vec3(
		x * cos_r - z * sin_r,
		vec.y,
		x * sin_r + z * cos_r
	)

def adjust_offset_for_rotation(pos_offset, rotation_degrees, structure_size=10):
	if rotation_degrees == 90:
		return pos_offset + Vec3(structure_size, 0, 0)
	elif rotation_degrees == 180:
		return pos_offset + Vec3(structure_size, 0, structure_size)
	elif rotation_degrees == 270:
		return pos_offset + Vec3(0, 0, structure_size)
	return pos_offset


# === UI ===
ui_scale = 0.7
panel_x = -0.7
panel_width = 0.3
ui_x = panel_x - panel_width / 2 + 0.05
ui_top = 0.43
ui_spacing = 0.09

Panel(
	scale=(panel_width, 0.45),
	position=(panel_x, 0.25),
	color=color.rgba(0, 0, 0, 0.85)
)

Text("Width", position=(ui_x, ui_top), scale=ui_scale, color=color.white)
width_slider = Slider(min=5, max=100, step=1, default=11,
	position=(panel_x, ui_top - 0.05), scale=ui_scale)
width_slider.scale_x = panel_width * 2 - 0.08

Text("Height", position=(ui_x, ui_top - ui_spacing), scale=ui_scale, color=color.white)
height_slider = Slider(min=1, max=10, step=1, default=2,
	position=(panel_x, ui_top - ui_spacing - 0.05), scale=ui_scale)
height_slider.scale_x = panel_width * 2 - 0.08

generate_button = Button(text="Generate", position=(panel_x, ui_top - ui_spacing * 2), scale=(0.25, 0.036))
block_count_text = Text(text="Structures: 0", position=(panel_x, ui_top - ui_spacing * 2.7),
	scale=ui_scale * 0.9, color=color.white, origin=(0, 0.5))
progress_text = Text(text="", position=(panel_x, ui_top - ui_spacing * 3.4),
	scale=ui_scale * 0.9, color=color.white, origin=(0, 0.5))


def input(key):
	if key == 'left mouse down' and generate_button.hovered:
		global world_width, world_height
		world_width = int(width_slider.value)
		world_height = int(height_slider.value)
		generate_world()

generate_world()
app.run()
