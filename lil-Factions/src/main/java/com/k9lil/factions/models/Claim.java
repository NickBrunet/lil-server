package com.k9lil.factions.models;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Objects;

public class Claim {

    private final String worldName;
    private final int x;
    private final int z;

    public Claim(String worldName, int x, int z) {
        this.worldName = worldName;
        this.x = x;
        this.z = z;
    }

    public Claim(Chunk chunk) {
        this(chunk.getWorld().getName(), chunk.getX(), chunk.getZ());
    }

    public Claim(Location location) {
        Chunk chunk = location.getChunk();
        this.worldName = chunk.getWorld().getName();
        this.x = chunk.getX();
        this.z = chunk.getZ();
    }

    public String getWorldName() {
        return worldName;
    }

    public int getX() {
        return x;
    }

    public int getZ() {
        return z;
    }

    public Chunk getChunk() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        return world.getChunkAt(x, z);
    }

    public boolean matches(Chunk chunk) {
        return chunk.getX() == x && chunk.getZ() == z && chunk.getWorld().getName().equals(worldName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Claim that = (Claim) o;
        return x == that.x && z == that.z && worldName.equals(that.worldName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldName, x, z);
    }

    @Override
    public String toString() {
        return worldName + ":" + x + "," + z;
    }
}
