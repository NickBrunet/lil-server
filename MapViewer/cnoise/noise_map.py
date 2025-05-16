import numpy as np

class NoiseMap:
	def __init__(self, grid_size=100, num_points=25, power=1.5, tolerance=0.025):
		self.grid_size = grid_size
		self.num_points = num_points
		self.power = power
		self.tolerance = tolerance
		self.noise = None
		self.map = None
		self.generate()

	def generate(self):
		self.noise = self._generate_worley_f2_f1()
		sharpened = np.power(self.noise, self.power)
		self.map = self._extract_darkest(sharpened, self.tolerance)

	def _generate_worley_f2_f1(self):
		feature_points = np.random.rand(self.num_points, 2) * self.grid_size
		grid = np.zeros((self.grid_size, self.grid_size))

		it = np.nditer(grid, flags=['multi_index'], op_flags=['readwrite'])
		while not it.finished:
			x, z = it.multi_index
			pos = np.array([x, z])
			distances = np.linalg.norm(feature_points - pos, axis=1)
			sorted_dist = np.sort(distances)
			it[0] = sorted_dist[1] - sorted_dist[0]  # F2 - F1
			it.iternext()

		# Normalize 0–1
		grid = (grid - np.min(grid)) / (np.max(grid) - np.min(grid))
		return grid

	def _extract_darkest(self, sharpened_noise, tolerance):
		min_val = np.min(sharpened_noise)
		# 0 = structure, 1 = path
		mask = (sharpened_noise <= min_val + tolerance).astype(int)
		return mask

	def get_array(self):
		"""Returns 2D array [x][z] where 0 = structure, 1 = path."""
		return self.map
