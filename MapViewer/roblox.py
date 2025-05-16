import pyautogui
import pytesseract
from PIL import Image
import time
from datetime import datetime

# Set path to tesseract if it's not in PATH
# pytesseract.pytesseract.tesseract_cmd = r'C:\Program Files\Tesseract-OCR\tesseract.exe'

def capture_stock_section(region):
	"""Capture a screenshot of a specific region and return OCR result"""
	screenshot = pyautogui.screenshot(region=region)
	text = pytesseract.image_to_string(screenshot)
	return text.strip()

def scroll_menu(amount=1, direction='down'):
	"""Simulate scroll"""
	for _ in range(amount):
		pyautogui.scroll(-100 if direction == 'down' else 100)
		time.sleep(0.5)

def log_stocks(log_file='stock_log.txt'):
	timestamp = datetime.now().strftime('%Y-%m-%d %H:%M:%S')
	print(f"[{timestamp}] Capturing stock...")

	stocks = []

	# Example: capture 3 visible chunks by scrolling
	for _ in range(3):
		text = capture_stock_section(region=(100, 200, 300, 400))  # Update to match crop menu region
		stocks.append(text)
		scroll_menu(1, 'down')

	# Scroll back up to reset view
	scroll_menu(3, 'up')

	# Save to log file
	with open(log_file, 'a') as f:
		f.write(f"\n--- {timestamp} ---\n")
		for block in stocks:
			f.write(block + "\n")

def run_logger(interval_minutes=5):
	while True:
		log_stocks()
		time.sleep(interval_minutes * 60)

# Start the script
run_logger()
