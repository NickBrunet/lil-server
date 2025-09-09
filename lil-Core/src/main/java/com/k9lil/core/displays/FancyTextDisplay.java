package com.k9lil.core.displays;

import com.k9lil.core.utils.ColorUtil;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FancyTextDisplay extends Display {

    private final List<String> titleLines = new ArrayList<>();
    private final List<String> bodyLines = new ArrayList<>();

    private float titleScale = 2.0f;
    private float bodyScale = 1.0f;
    private float backgroundOpacity = 0.5f;
    private String clickCommand;


    public FancyTextDisplay(UUID id, String name, Location location) {
        super(id, name, location);
    }

    // === Title and Body ===
    public List<String> getTitleLines() { return titleLines; }
    public List<String> getBodyLines() { return bodyLines; }
    public Optional<String> getClickCommand() { return Optional.ofNullable(clickCommand); }

    public void addTitleLine(String line) {
        List<String> split = ColorUtil.splitLine(line, 30); // keeps colors correct
        this.titleLines.addAll(split);
    }
    public void addBodyLine(String line) {
        List<String> split = ColorUtil.splitLine(line, 30); // keeps colors correct
        this.bodyLines.addAll(split);
    }

    public void clearTitle() { titleLines.clear(); }
    public void clearBody() { bodyLines.clear(); }

    // === Appearance ===
    public float getTitleScale() { return titleScale; }
    public float getBodyScale() { return bodyScale; }
    public float getBackgroundOpacity() { return backgroundOpacity; }

    public void setTitleScale(float scale) { this.titleScale = scale; }
    public void setBodyScale(float scale) { this.bodyScale = scale; }
    public void setBackgroundOpacity(float opacity) { this.backgroundOpacity = opacity; }
    public void setClickCommand(String command) { this.clickCommand = command; }
    /**
     * Sets both title and body scale with title being 50% larger.
     * e.g., input 1.0f → body = 1.0f, title = 1.5f
     */
    public void setUnifiedScale(float baseScale) {
        this.bodyScale = baseScale;
        this.titleScale = baseScale * 2f;
    }

    @Override
    public String getType() {
        return "fancytext";
    }
}

