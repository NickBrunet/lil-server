import os
import gzip
import nbtlib
from nbtlib.tag import Compound, List, Short, Byte, Int, String, ByteArray

INPUT_FOLDER = "input_nbt"
OUTPUT_FOLDER = "output_schem"
os.makedirs(OUTPUT_FOLDER, exist_ok=True)

def to_index(x, y, z, width, height):
	return y * width * width + z * width + x

def make_schematic(name, size, blocks):
	width, height, length = size
	block_ids = bytearray(width * height * length)
	data = bytearray(width * height * length)

	for block in blocks:
		state = block["state"]
		pos = block["pos"]
		x, y, z = pos
		index = to_index(x, y, z, width, height)
		block_ids[index] = state  # assumes palette is <256 entries
		data[index] = 0  # no block data used

	schem = nbtlib.Compound({
		"Width": Short(width),
		"Height": Short(height),
		"Length": Short(length),
		"Materials": String("Alpha"),
    "Blocks": ByteArray(block_ids),
    "Data": ByteArray(data),
		"Entities": List[Compound]([]),
		"TileEntities": List[Compound]([]),
	})

	return schem

for file in os.listdir(INPUT_FOLDER):
	if not file.endswith(".nbt"):
		continue

	path = os.path.join(INPUT_FOLDER, file)
	name = file.replace(".nbt", "")

	try:
		root = nbtlib.load(path)
		size = root["size"]
		blocks = root["blocks"]

		schem = make_schematic(name, size, blocks)

		out_path = os.path.join(OUTPUT_FOLDER, f"{name}.schem")
		nbtlib.File({"Schematic": schem}).save(out_path, gzipped=True)

		print(f"✅ Converted {file} → {name}.schem")

	except Exception as e:
		print(f"❌ Failed to convert {file}: {e}")
