import matplotlib.pyplot as plt
import matplotlib.patches as patches
import numpy as np
from cnoise.noise_map import NoiseMap
from collections import deque

# === LOAD NOISE MAP ===

def label_blobs(mask):
	n = mask.shape[0]
	labels = -np.ones_like(mask, dtype=int)
	blob_id = 0

	for y in range(n):
		for x in range(n):
			if mask[y][x] == 0 and labels[y][x] == -1:
				queue = deque([(x, y)])
				while queue:
					cx, cy = queue.popleft()
					if not (0 <= cx < n and 0 <= cy < n): continue
					if mask[cy][cx] != 0 or labels[cy][cx] != -1: continue
					labels[cy][cx] = blob_id
					for dx, dy in [(-1,0),(1,0),(0,-1),(0,1)]:
						queue.append((cx + dx, cy + dy))
				blob_id += 1

	return labels, blob_id

def compute_mountain_gradient(mask, labels, blob_count):
	n = mask.shape[0]
	gradient_map = np.zeros_like(mask, dtype=int)

	for blob_id in range(blob_count):
		points = np.argwhere(labels == blob_id)
		if len(points) == 0:
			continue

		# Apply PCA to find main axis of the blob
		pca = PCA(n_components=1)
		pca.fit(points)
		proj = pca.transform(points).flatten()

		# Get 10% of points around the center of the ridge axis
		center_value = np.median(proj)
		center_indices = np.argsort(np.abs(proj - center_value))[:max(1, len(points) // 10)]
		core_points = [tuple(points[i]) for i in center_indices]

		# Compute maximum distance from any point to the nearest core point
		max_dist = max(min(np.linalg.norm([x - cx, y - cy]) for (cy, cx) in core_points) for y, x in points)

		# Assign gradient values
		for y, x in points:
			dist = min(np.linalg.norm([x - cx, y - cy]) for (cy, cx) in core_points)
			normalized = 1.0 - (dist / max_dist) if max_dist > 0 else 1.0
			gradient_map[y][x] = int(normalized * 100)

	return gradient_map

def draw_noise_map_with_density(mask, density_map):
	n = mask.shape[0]
	fig, ax = plt.subplots(figsize=(10, 10))
	for y in range(n):
		for x in range(n):
			if mask[y][x] == 1:
				color = '#b3ecff'
			elif mask[y][x] == 0:
				norm = density_map[y][x] / 100
				gray = 1.0 - norm
				color = (gray, gray, gray)
			else:
				color = 'black'
			rect = patches.Rectangle((x, n - y - 1), 1, 1, facecolor=color, edgecolor='black', linewidth=0.1)
			ax.add_patch(rect)

			if mask[y][x] == 0:
				ax.text(x + 0.5, n - y - 1 + 0.5, str(density_map[y][x]), color='red', ha='center', va='center', fontsize=6)

	ax.set_xlim(0, n)
	ax.set_ylim(0, n)
	ax.set_aspect('equal')
	ax.set_xticks([])
	ax.set_yticks([])
	plt.tight_layout()
	plt.show()

if __name__ == "__main__":
	nmap = NoiseMap(grid_size=100)
	mask = nmap.get_array()  # 0 = mountain blob, 1 = path
	print(f"✅ Pathable tiles: {(mask == 0).sum()} | Solid (path): {(mask == 1).sum()}")
	labels, blob_count = label_blobs(mask)
	density = compute_mountain_gradient(mask, labels, blob_count)
	draw_noise_map_with_density(mask, density)
