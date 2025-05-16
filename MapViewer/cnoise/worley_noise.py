import numpy as np
import matplotlib.pyplot as plt
from matplotlib.widgets import Button, Slider

from noise_map import NoiseMap

# ======= INITIALIZE MAP =======
grid_size = 100
num_points = 25
initial_power = 1.5
initial_tolerance = 0.025

noise = NoiseMap(grid_size=grid_size, num_points=num_points, power=initial_power, tolerance=initial_tolerance)
raw_noise = noise.noise
mask = noise.get_array()

# ======= SETUP PLOT =======
fig, ax = plt.subplots()
plt.subplots_adjust(bottom=0.35)
display = ax.imshow(raw_noise, cmap='gray_r')
ax.set_title("Worley Noise - Gradient")

# ======= SLIDERS =======
ax_power = plt.axes([0.15, 0.25, 0.65, 0.03])
slider_power = Slider(ax_power, 'Sharpness (Power)', 0.1, 5.0, valinit=initial_power, valstep=0.1)

ax_tolerance = plt.axes([0.15, 0.2, 0.65, 0.03])
slider_tolerance = Slider(ax_tolerance, 'Dark Tolerance', 0.0, 0.1, valinit=initial_tolerance, valstep=0.005)

# ======= TOGGLE BUTTON =======
toggle_state = {'gradient': True}

def toggle_display(event=None):
	toggle_state['gradient'] = not toggle_state['gradient']
	update_display()

ax_button = plt.axes([0.4, 0.05, 0.2, 0.075])
btn = Button(ax_button, 'Toggle View')
btn.on_clicked(toggle_display)

# ======= UPDATE FUNCTION =======
def update_display(val=None):
	global noise, raw_noise, mask
	new_power = slider_power.val
	new_tolerance = slider_tolerance.val

	# Rebuild map
	noise = NoiseMap(grid_size=grid_size, num_points=num_points, power=new_power, tolerance=new_tolerance)
	raw_noise = noise.noise
	mask = noise.get_array()

	# View selection
	if toggle_state['gradient']:
		display.set_data(raw_noise)
		ax.set_title(f"Worley Noise - Power: {new_power:.2f}")
	else:
		display.set_data(mask)
		ax.set_title(f"Ridge Mask - Tolerance: {new_tolerance:.3f}")

	fig.canvas.draw_idle()

# ======= CONNECT SLIDERS =======
slider_power.on_changed(update_display)
slider_tolerance.on_changed(update_display)

plt.show()
