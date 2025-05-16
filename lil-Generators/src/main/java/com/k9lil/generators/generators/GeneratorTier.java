package com.k9lil.generators.generators;

import org.bukkit.Material;

public class GeneratorTier {
    private final int tier;
    private final long tickInterval;
    private final int coinOutput;
    private final Material blockMaterial;
    private final int upgradeCost;

    public GeneratorTier(int tier, long tickInterval, int coinOutput, Material blockMaterial, int upgradeCost) {
        this.tier = tier;
        this.tickInterval = tickInterval;
        this.coinOutput = coinOutput;
        this.blockMaterial = blockMaterial;
        this.upgradeCost = upgradeCost;
    }

    // == GETTERS ==
    public int getTier() { return tier; }
    public long getTickInterval() { return tickInterval; }
    public int getCoinOutput() { return coinOutput; }
    public Material getBlockMaterial() { return blockMaterial; }
    public int getUpgradeCost() { return upgradeCost; }
}
