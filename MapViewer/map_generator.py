import random
from cnoise.noise_map import NoiseMap  # Ensure noise_map.py is in the same directory

STRUCTURES = ("block", "block_arch", "block_arch_glass", "block_stairs", "block_stairs_glass","block_no_corner","block_no_middle","block_no_top","block_pillar","block_pillar_stairs","block_pillar_no_top","block_scaffold","block_scaffold_no_top")
TOP = ("block_stairs", "block_pillar_stairs", "block_stairs_glass", "block_arch", "block_arch_glass")
NOT_TOP = ("block_scaffold_no_top", "block_pillar_no_top", "block_no_top")

class MapGenerator:
	def __init__(self, size=100, max_height=2, power=1.5, tolerance=0.025):
		self.size = size
		self.max_height = max_height
		self.radius = 3  # Radius to check around for nearby paths

		self.noise = NoiseMap(grid_size=size, num_points=30, power=power, tolerance=tolerance)
		self.path_map = self.noise.get_array()  # 1 = path, 0 = structure

	def generate(self):
		chunks = []

		for x in range(self.size):
			for z in range(self.size):
				if self.path_map[x][z] == 1:
					continue  # Skip path tiles

				column = []
				previousStructure = random.choice(STRUCTURES)
				column.append(previousStructure)
				for y in range(1, self.max_height - 1):
					found = False
					while not found:
						appendedStructure = random.choice(STRUCTURES)
						if random.random() > 0.7 and (previousStructure not in TOP):
							if not (y == self.max_height - 1 and appendedStructure not in NOT_TOP):
								column.append(appendedStructure)
								previousStructure = appendedStructure
								found = True
						else:
							break

				column != []

				chunks.append({
					"pos": (x, z),
					"layers": column,
					"rotations": [random.choice([0, 90, 180, 270]) for _ in column]
				})

		return chunks
