package com.k9lil.core.displays;

import com.k9lil.core.LilCore;
import com.k9lil.core.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

public class FancyTextManager {

    private final LilCore lilCore;
    private final FancyTextStorage storage;

    private final Map<UUID, FancyTextDisplay> activeDisplays = new HashMap<>();
    private final Map<UUID, List<Entity>> liveEntities = new HashMap<>();
    private final Map<String, FancyTextDisplay> displaysByName = new HashMap<>();

    public FancyTextManager(LilCore lilCore) {
        this.lilCore = lilCore;
        this.storage = new FancyTextStorage(lilCore);

        // Load only after all worlds are available
        Bukkit.getScheduler().runTask(lilCore, () -> {
            List<FancyTextDisplay> loaded = storage.loadAll();
            for (FancyTextDisplay display : loaded) {
                register(display); // this will now be safe
            }
            lilCore.getLogger().info("[Displays] FancyText displays registered after world load.");
        });
    }

    public void setUnifiedScale(String name, float baseScale) {
        getByName(name).ifPresent(display -> {
            display.setUnifiedScale(baseScale);
            update(display);
        });
    }

    public void setOpacity(String name, float opacity) {
        getByName(name).ifPresent(display -> {
            display.setBackgroundOpacity(opacity);
            update(display);
        });
    }

    public void register(FancyTextDisplay display) {
        activeDisplays.put(display.getId(), display);
        displaysByName.put(display.getName(), display);
        storage.save(display);
        spawnEntities(display);
    }

    public void update(FancyTextDisplay display) {
        storage.save(display);
        despawnEntities(display.getId());
        spawnEntities(display);
    }

    public void remove(UUID id) {
        FancyTextDisplay removed = activeDisplays.remove(id);
        if (removed != null) {
            displaysByName.remove(removed.getName());
            despawnEntities(id);
            storage.delete(id);
        }
    }

    public boolean removeByName(String name) {
        FancyTextDisplay display = displaysByName.remove(name.toLowerCase());
        if (display != null) {
            remove(display.getId());
            return true;
        }
        return false;
    }

    public Optional<FancyTextDisplay> get(UUID id) {
        return Optional.ofNullable(activeDisplays.get(id));
    }

    public Optional<FancyTextDisplay> getByName(String name) {
        return Optional.ofNullable(displaysByName.get(name));
    }

    public Collection<FancyTextDisplay> getAll() {
        return activeDisplays.values();
    }

    private void spawnEntities(FancyTextDisplay display) {
        World world = display.getLocation().getWorld();
        if (world == null) return;

        Location base = display.getLocation();
        List<Entity> spawned = new ArrayList<>();

        float titleScale = display.getTitleScale();
        float bodyScale = display.getBodyScale();
        float opacity = display.getBackgroundOpacity();

        double offset = 0.275;
        double titleSpacing = offset * titleScale;
        double bodySpacing = offset * bodyScale;

        int titleIndex = 0;
        for (String originalLine : display.getTitleLines()) {
            for (String splitLine : ColorUtil.splitLine(originalLine, 30)) {
                Location loc = base.clone().add(0, -titleIndex * titleSpacing, 0);
                TextDisplay td = world.spawn(loc, TextDisplay.class, text -> {
                    text.setText(ColorUtil.format(splitLine));
                    text.setBillboard(TextDisplay.Billboard.FIXED);
                    text.setSeeThrough(false);
                    text.setPersistent(false);
                    text.addScoreboardTag("fancytext:" + display.getId());
                    text.setBackgroundColor(org.bukkit.Color.fromARGB((int)(opacity * 255), 0, 0, 0));
                    text.setTransformation(new Transformation(
                            new Vector3f(0, 0, 0),
                            new Quaternionf(),
                            new Vector3f(titleScale, titleScale, 0.0f),
                            new Quaternionf()
                    ));
                });
                spawned.add(td);
                titleIndex++;
            }
        }

        double bodyYOffset = -titleIndex * titleSpacing + (offset / 2);
        int bodyIndex = 0;
        for (String originalLine : display.getBodyLines()) {
            for (String splitLine : ColorUtil.splitLine(originalLine, 30)) {
                Location loc = base.clone().add(0, bodyYOffset - bodyIndex * bodySpacing, 0);
                TextDisplay td = world.spawn(loc, TextDisplay.class, text -> {
                    text.setText(ColorUtil.format(splitLine));
                    text.setBillboard(TextDisplay.Billboard.FIXED);
                    text.setSeeThrough(false);
                    text.setPersistent(false);
                    text.addScoreboardTag("fancytext:" + display.getId());
                    text.setBackgroundColor(org.bukkit.Color.fromARGB((int)(opacity * 255), 0, 0, 0));
                    text.setTransformation(new Transformation(
                            new Vector3f(0, 0, 0),
                            new Quaternionf(),
                            new Vector3f(bodyScale, bodyScale, 0.0f),
                            new Quaternionf()
                    ));
                });
                spawned.add(td);
                bodyIndex++;
            }
        }

        if (display.getClickCommand().isPresent()){
            spawnBodyHitboxes(world, base, display.getId(), bodyScale, bodySpacing, display.getBodyLines(), bodyYOffset, spawned);
        }

        liveEntities.put(display.getId(), spawned);
    }

    private void spawnBodyHitboxes(World world, Location base, UUID id, float scale, double spacing, List<String> lines, double yStartOffset, List<Entity> spawned) {
        int visualLineIndex = 0; // tracks rendered lines
        int nonEmptyLineCount = 0; // counts valid lines for hitboxes

        for (String originalLine : lines) {
            for (String splitLine : ColorUtil.splitLine(originalLine, 30)) {
                String stripped = ColorUtil.stripColorCodes(splitLine);
                if (stripped.trim().isEmpty()) {
                    visualLineIndex++;
                    continue;
                }

                if (nonEmptyLineCount % 2 == 0) {
                    Location center = base.clone().add(0, yStartOffset - visualLineIndex * spacing, 0);
                    double width = splitLine.length() * 0.06 * scale;
                    double halfWidth = width / 2.0;
                    double radians = Math.toRadians(base.getYaw());

                    double[] xOffsets = {-halfWidth, 0, halfWidth};

                    for (double offset : xOffsets) {
                        double offsetX = Math.cos(radians) * offset;
                        double offsetZ = Math.sin(radians) * offset;
                        Location loc = center.clone().add(offsetX, 0, offsetZ);

                        ArmorStand stand = world.spawn(loc, ArmorStand.class, a -> {
                            a.setInvisible(true);
                            a.setMarker(false);
                            a.setGravity(false);
                            a.setCollidable(false);
                            a.setPersistent(false);
                            a.setCustomNameVisible(false);
                            a.addScoreboardTag("fancytext:" + id);
                        });
                        spawned.add(stand);
                    }
                }

                nonEmptyLineCount++;
                visualLineIndex++;
            }
        }
    }


    public void despawnEntities(UUID id) {
        List<Entity> entities = liveEntities.remove(id);
        if (entities != null) {
            for (Entity e : entities) e.remove();
        }
    }
}
