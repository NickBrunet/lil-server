import nbtlib
import json

# Map Minecraft block names to RGB values (0.0–1.0 range)
block_palette = {
	'minecraft:cyan_concrete': [0.0, 1.0, 1.0],
	'minecraft:cyan_stained_glass': [0.0, 0.8, 1.0],
	'minecraft:white_concrete': [1.0, 1.0, 1.0],
	'minecraft:black_concrete': [0.0, 0.0, 0.0],
	'minecraft:air': None,
}

def nbt_to_json(nbt_path, output_path):
	nbt = nbtlib.load(nbt_path)
	structure = nbt['blocks']
	size = nbt['size']

	# Create empty 3D array: [z][y][x]
	output = [[[None for _ in range(size[0])]
	                   for _ in range(size[1])]
	                   for _ in range(size[2])]

	for block in structure:
		x, y, z = block['pos']
		state_index = block['state']
		state = nbt['palette'][state_index]
		block_name = state['Name']
		color = block_palette.get(block_name, None)
		output[z][y][x] = color

	with open(output_path, 'w') as f:
		json.dump(output, f, indent=2)

	print(f"✅ Converted {nbt_path} to {output_path}")

# Example usage
if __name__ == "__main__":
	nbt_to_json("input_nbt/block.nbt", "output_json/block.json")
	nbt_to_json("input_nbt/block_stairs.nbt", "output_json/block_stairs.json")
	nbt_to_json("input_nbt/block_scaffold.nbt", "output_json/block_scaffold.json")
	nbt_to_json("input_nbt/block_scaffold_no_top.nbt", "output_json/block_scaffold_no_top.json")
	nbt_to_json("input_nbt/block_pillar.nbt", "output_json/block_pillar.json")
	nbt_to_json("input_nbt/block_pillar_stairs.nbt", "output_json/block_pillar_stairs.json")
	nbt_to_json("input_nbt/block_pillar_no_top.nbt", "output_json/block_pillar_no_top.json")
	nbt_to_json("input_nbt/block_no_middle.nbt", "output_json/block_no_middle.json")
	nbt_to_json("input_nbt/block_no_corner.nbt", "output_json/block_no_corner.json")
	nbt_to_json("input_nbt/block_arch.nbt", "output_json/block_arch.json")
	nbt_to_json("input_nbt/block_arch_glass.nbt", "output_json/block_arch_glass.json")
	nbt_to_json("input_nbt/block_no_top.nbt", "output_json/block_no_top.json")
	nbt_to_json("input_nbt/block_stairs_glass.nbt", "output_json/block_stairs_glass.json")
