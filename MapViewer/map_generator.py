import random
from cnoise.noise_map import NoiseMap  # Ensure noise_map.py is in the same directory

STRUCTURES = ("block","block")

class MapGenerator:
	def __init__(self, size=100, max_height=2, power=1.5, tolerance=0.025):
		self.size = size
		self.max_height = max_height
		self.radius = 3  # Radius to check around for nearby paths
		self.min_chance = 0.35  # Near path
		self.max_chance = 0.85  # Far from path

		self.noise = NoiseMap(grid_size=size, num_points=30, power=power, tolerance=tolerance)
		self.path_map = self.noise.get_array()  # 1 = path, 0 = structure

	def generate(self):
		chunks = []

		for x in range(self.size):
			for z in range(self.size):
				if self.path_map[x][z] == 1:
					continue  # Skip path tiles

				column = []
				column.append(random.choice(STRUCTURES))

				chunks.append({
					"pos": (x, z),
					"layers": column
				})

		return chunks
