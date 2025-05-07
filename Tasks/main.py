
import os
import csv
from datetime import datetime, timedelta
from collections import defaultdict

# === CONFIGURATION ===
WEEKS_FOLDER = "weeks"
DATE_FORMAT = "%Y-%m-%d"
PROJECT_START_DATE = datetime(2025, 5, 8)

# === FILE OPERATIONS ===
def load_week_tasks(week_number):
	week_file = os.path.join(WEEKS_FOLDER, f"week{week_number}.csv")
	if not os.path.exists(week_file):
		print(f"❌ Week {week_number} file not found.")
		return None, None
	with open(week_file, newline='', encoding='utf-8') as csvfile:
		reader = list(csv.DictReader(csvfile))
	return list(reader), week_file

def save_week_tasks(week_file, tasks):
	with open(week_file, 'w', newline='', encoding='utf-8') as csvfile:
		fieldnames = ['Group', 'Task', 'Score', 'Late', 'CompletedDate', 'Prerequisite']
		writer = csv.DictWriter(csvfile, fieldnames=fieldnames)
		writer.writeheader()
		for task in tasks:
			writer.writerow(task)

# === INFORMATION ===
def summarize_all_tasks():
	counts = {
		"Total Tasks": 0,
		"Completed": 0,
		"Completed Late": 0,
		"In Progress": 0,
		"Not Started": 0
	}
	for filename in os.listdir(WEEKS_FOLDER):
		if filename.startswith("week") and filename.endswith(".csv"):
			with open(os.path.join(WEEKS_FOLDER, filename), newline='', encoding='utf-8') as f:
				reader = csv.DictReader(f)
				for row in reader:
					score = int(row.get("Score", 0))
					late = row.get("Late", "False") == "True"
					counts["Total Tasks"] += 1
					if score == 100:
						if late:
							counts["Completed Late"] += 1
						else:
							counts["Completed"] += 1
					elif score > 0:
						counts["In Progress"] += 1
					else:
						counts["Not Started"] += 1
	print("\n📊 Project Task Summary")
	print("-" * 30)
	for key, val in counts.items():
		print(f"{key:<18}: {val}")
	print("-" * 30 + "\n")

# === DISPLAY ===
def get_week_range(week_number):
	start_date = PROJECT_START_DATE + timedelta(weeks=week_number - 1)
	end_date = start_date + timedelta(days=7)
	return start_date.strftime(DATE_FORMAT), end_date.strftime(DATE_FORMAT)

def display_tasks(tasks, week_number):
	start_str, end_str = get_week_range(week_number)
	print(f"\n📅 WEEK {week_number} TASKS ({start_str} to {end_str}):\n" + "-" * 50)

	grouped = defaultdict(list)
	for idx, task in enumerate(tasks):
		grouped[task.get("Group", "Ungrouped")].append((idx, task))

	for group, items in grouped.items():
		print(f"\n📁 {group}")
		for idx, row in items:
			score = row.get("Score", "0")
			late = row.get("Late", "False")
			prereq = row.get("Prerequisite", "")
			status = f"{score}%{' (late)' if late == 'True' else ''}"
			prefix = f"  {idx + 1}. "
			postfix = f"[{status}] {row['Task']}"
			if prereq.strip():
				postfix += f" (Depends on: {prereq})"
			print(f"{prefix}{postfix}")
	print("\n" + "-" * 50)

def calculate_completion(tasks):
	total = len(tasks)
	if total == 0:
		return 0
	total_score = sum(int(t.get("Score", "0")) for t in tasks)
	return total_score / total

# === LOGIC ===
def get_week_thursday(week_number):
	start_of_week = PROJECT_START_DATE + timedelta(weeks=week_number - 1)
	return start_of_week + timedelta(days=6)

def update_task_score(tasks, week_number):
	try:
		task_num = int(input("Enter task number to update: ")) - 1
		if not 0 <= task_num < len(tasks):
			print("❌ Invalid task number.")
			return

		task = tasks[task_num]
		today = datetime.now()
		score_input = input("New score (0–100, multiples of 10): ").strip()

		if not score_input.isdigit() or int(score_input) % 10 != 0 or not (0 <= int(score_input) <= 100):
			print("❌ Invalid score.")
			return

		score = int(score_input)
		task['Score'] = str(score)

		if score == 100:
			thursday = get_week_thursday(week_number)
			task['Late'] = str(today > thursday)
			task['CompletedDate'] = today.strftime(DATE_FORMAT)
		else:
			task['Late'] = "False"
			task['CompletedDate'] = ""

		print("✅ Task updated.")
	except ValueError:
		print("❌ Invalid input.")

# === TOTAL PROJECT COMPLETION ===
def calculate_total_project_completion():
	total_tasks = 0
	total_score = 0

	for filename in os.listdir(WEEKS_FOLDER):
		if filename.startswith("week") and filename.endswith(".csv"):
			path = os.path.join(WEEKS_FOLDER, filename)
			with open(path, newline='', encoding='utf-8') as f:
				reader = csv.DictReader(f)
				tasks = list(reader)
				total_tasks += len(tasks)
				total_score += sum(int(t.get("Score", "0")) for t in tasks)

	if total_tasks == 0:
		return 0
	return total_score / total_tasks

# === MAIN LOOP ===
def main():
	print("=== Minecraft Project Time Manager ===")
	while True:
		week_input = input("Enter week number (1–12), 'i' for info, or 'q' to quit: ").strip().lower()
		if week_input == 'q':
			break
		if week_input == 'i':
			summarize_all_tasks()
			continue
		if not week_input.isdigit():
			print("❌ Please enter a valid number.")
			continue

		week_number = int(week_input)
		tasks, week_file = load_week_tasks(week_number)
		if tasks is None:
			continue

		while True:
			display_tasks(tasks, week_number)
			weekly_percent = calculate_completion(tasks)
			total_percent = calculate_total_project_completion()
			print(f"📊 Weekly Completion: {weekly_percent:.1f}%")
			print(f"📈 Total Completion:  {total_percent:.1f}%")

			action = input("Enter 'e' to edit a task, 'b' to go back: ").strip().lower()
			if action == 'e':
				update_task_score(tasks, week_number)
				save_week_tasks(week_file, tasks)
			elif action == 'b':
				break
			else:
				print("❌ Unknown command.")

if __name__ == "__main__":
	main()
