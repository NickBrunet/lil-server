package com.k9lil.core.worldgen.structure;

import java.util.List;
import java.util.Random;
import java.util.Set;

public class StructurePool {

    private static final List<String> STRUCTURES = List.of(
            "block", "block_arch", "block_arch_glass", "block_stairs", "block_stairs_glass",
            "block_no_corner", "block_no_middle", "block_no_top", "block_pillar",
            "block_pillar_stairs", "block_pillar_no_top", "block_scaffold", "block_scaffold_no_top"
    );

    private static final Set<String> TOP = Set.of(
            "block_stairs", "block_pillar_stairs", "block_stairs_glass", "block_arch", "block_arch_glass"
    );

    private static final Set<String> NOT_TOP = Set.of(
            "block_scaffold_no_top", "block_pillar_no_top", "block_no_top"
    );

    private static final String AIR = "block_air";
    private static final String PATH = "block_path";

    private static final Random random = new Random();

    public static String getRandomStructure() {
        return STRUCTURES.get(random.nextInt(STRUCTURES.size()));
    }

    public static String getEmptyStructure() { return AIR; }

    public static String getPathStructure() { return PATH; }

    public static int getRandomRotation() {
        return List.of(0, 90, 180, 270).get(random.nextInt(4));
    }

    public static boolean isTop(String id) {
        return TOP.contains(id);
    }

    public static boolean isNotAllowedOnTop(String id) { return NOT_TOP.contains(id); }
}
