
import os
import csv
from datetime import datetime, timedelta
from collections import defaultdict
import tkinter as tk
from tkinter import ttk, messagebox, simpledialog

WEEKS_FOLDER = "weeks"
DATE_FORMAT = "%Y-%m-%d %H:%M"
PROJECT_START_DATE = datetime(2025, 5, 8)

def get_week_file_path(week_number):
	return os.path.join(WEEKS_FOLDER, f"week{week_number}.csv")

def load_tasks(week_number):
	path = get_week_file_path(week_number)
	if not os.path.exists(path):
		return [], path
	with open(path, newline='', encoding='utf-8') as f:
		reader = list(csv.DictReader(f))
	return list(reader), path

def save_tasks(path, tasks):
	with open(path, 'w', newline='', encoding='utf-8') as f:
		fieldnames = ['Group', 'Task', 'Score', 'Late', 'CompletedDate', 'Prerequisite']
		writer = csv.DictWriter(f, fieldnames=fieldnames)
		writer.writeheader()
		for task in tasks:
			writer.writerow(task)

def summarize_all_tasks():
	counts = defaultdict(int)
	total_score = 0
	for filename in os.listdir(WEEKS_FOLDER):
		if filename.startswith("week") and filename.endswith(".csv"):
			with open(os.path.join(WEEKS_FOLDER, filename), newline='', encoding='utf-8') as f:
				for row in csv.DictReader(f):
					score = int(row.get("Score", 0))
					late = row.get("Late", "False") == "True"
					total_score += score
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
	return counts, total_score

class TaskManagerApp:
	def __init__(self, root):
		self.root = root
		self.root.title("Minecraft Project Task Manager")
		self.tasks = []
		self.week_path = ""
		self.selected_week = tk.IntVar(value=1)

		style = ttk.Style()
		style.theme_use("default")
		style.configure("Treeview",
			background="#2e2e2e",
			foreground="white",
			fieldbackground="#2e2e2e",
			font=("Segoe UI", 10),
			rowheight=26)
		style.map("Treeview", background=[("selected", "#4e4e4e")])
		style.configure("Treeview.Heading",
			background="#1e1e1e",
			foreground="white",
			font=("Segoe UI", 11, "bold"))

		header_frame = ttk.Frame(root)
		header_frame.pack(padx=10, pady=5)
		ttk.Label(header_frame, text="Select Week:").pack(side="left")
		self.week_selector = ttk.Combobox(header_frame, textvariable=self.selected_week, values=list(range(1, 18)), width=5)
		self.week_selector.pack(side="left", padx=5)
		self.week_selector.bind("<<ComboboxSelected>>", lambda e: self.load_week())

		self.status_label = ttk.Label(root, background="#1e1e1e", foreground="white", text="", font=("Segoe UI", 10, "bold"), anchor="center")
		self.status_label.pack(pady=8)

		columns = ("Task", "Score", "Late", "CompletedDate", "DependsOn")
		self.tree = ttk.Treeview(root, columns=columns, show="headings", height=25)
		for col in columns:
			self.tree.heading(col, text=col)
			self.tree.column(col, anchor="center", width=150 if col != "Task" else 400)
		self.tree.pack(padx=10, pady=5, fill="both", expand=True)

		ttk.Button(root, text="Edit Selected Task", command=self.edit_task).pack(pady=5)
		self.load_week()

	def load_week(self):
		week = self.selected_week.get()
		self.tasks, self.week_path = load_tasks(week)
		self.refresh_tree()
		self.update_status()

	def refresh_tree(self):
		task_statuses = []
		for t in self.tasks:
			s = int(t.get('Score', 0))
			l = t.get('Late', 'False') == 'True'
			if s == 100 and not l:
				task_statuses.append('green')
			elif s == 100 and l:
				task_statuses.append('red')
			elif s > 0:
				task_statuses.append('yellow')
			elif s == 0:
				task_statuses.append('white')
			else:
				task_statuses.append('pink')

		self.tree.delete(*self.tree.get_children())
		grouped = defaultdict(list)
		for i, task in enumerate(self.tasks):
			grouped[task.get("Group", "Ungrouped")].append((i, task))

		for group_name, items in grouped.items():
			group_id = self.tree.insert("", "end", text="", values=(f"📁 {group_name}", "", "", "", ""), tags=("group",))
			self.tree.item(group_id, open=True)

			for idx, task in items:
				score = int(task.get("Score", 0))
				late = task.get("Late", "False") == "True"
				date = task.get("CompletedDate", "")
				prereq = task.get("Prerequisite", "")
				status = task_statuses[idx]
				dep_display = ""

				if prereq.isdigit():
					pidx = int(prereq) - 1
					if 0 <= pidx < len(task_statuses):
						icon = {
							'green': '✅', 'red': '🟥', 'yellow': '🟡', 'white': '⬜', 'pink': '🌸'
						}.get(task_statuses[pidx], '')
						dep_display = f"{icon}{prereq}"
					else:
						dep_display = prereq

				self.tree.insert(group_id, 'end', iid=idx,
					values=(f"{idx+1}. {task['Task']}", f"{score}%", "Yes" if late else "No", date, dep_display),
					tags=(status,))

		self.tree.tag_configure("green", background="#24532d")
		self.tree.tag_configure("red", background="#592525")
		self.tree.tag_configure("yellow", background="#5e5e25")
		self.tree.tag_configure("white", background="#3e3e3e")
		self.tree.tag_configure("pink", background="#663366")

	def edit_task(self):
		selected = self.tree.selection()
		if not selected:
			messagebox.showwarning("No Selection", "Please select a task to edit.")
			return
		idx = int(selected[0])
		task = self.tasks[idx]

		score = simpledialog.askinteger("Update Score", f"Set score for: {task['Task']} (0-100, multiples of 10)", minvalue=0, maxvalue=100)
		if score is None or score % 10 != 0:
			messagebox.showerror("Invalid", "Score must be a multiple of 10 between 0–100.")
			return

		task['Score'] = str(score)
		if score == 100:
			week = self.selected_week.get()
			thursday = PROJECT_START_DATE + timedelta(weeks=week - 1, days=6)
			now = datetime.now()
			task['Late'] = str(now > thursday)
			task['CompletedDate'] = now.strftime(DATE_FORMAT)
		else:
			task['Late'] = "False"
			task['CompletedDate'] = ""

		save_tasks(self.week_path, self.tasks)
		self.refresh_tree()
		self.update_status()

	def update_status(self):
		if not self.tasks:
			self.status_label.config(text="No data loaded.")
			return
		week_score = sum(int(t.get("Score", 0)) for t in self.tasks)
		week_total = len(self.tasks)
		week_pct = (week_score / (week_total * 100)) * 100 if week_total else 0
		counts, total_score = summarize_all_tasks()
		total_tasks = counts["Total Tasks"]
		total_pct = (total_score / (total_tasks * 100)) * 100 if total_tasks else 0
		self.status_label.config(
			text=f"📅 Week Completion: {week_pct:.1f}%   |   📈 Total Completion: {total_pct:.1f}%   |   ✅ Completed: {counts['Completed']}   🟥 Late: {counts['Completed Late']}   🟡 In Progress: {counts['In Progress']}   ⬜ Not Started: {counts['Not Started']}"
		)

# === RUN APP ===
if __name__ == "__main__":
	root = tk.Tk()
	root.configure(bg="#1e1e1e")
	app = TaskManagerApp(root)
	root.mainloop()
