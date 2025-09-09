package com.k9lil.core.worldgen.map;

import java.util.Arrays;
import java.util.Random;

public class MapNoise {
    private final int gridSize;
    private final int numPoints;
    private final double power;
    private final double tolerance;

    private final int[][] map;

    public MapNoise(int gridSize, int numPoints, double power, double tolerance) {
        this.gridSize = gridSize;
        this.numPoints = numPoints;
        this.power = power;
        this.tolerance = tolerance;
        this.map = generate();
    }

    public int[][] getMap() {
        return map;
    }

    private int[][] generate() {
        double[][] noise = generateWorleyF2MinusF1();
        double[][] sharpened = sharpen(noise);
        return extractDarkest(sharpened);
    }

    private double[][] generateWorleyF2MinusF1() {
        Random rand = new Random();
        double[][] grid = new double[gridSize][gridSize];
        double[][] points = new double[numPoints][2];

        for (int i = 0; i < numPoints; i++) {
            points[i][0] = rand.nextDouble() * gridSize;
            points[i][1] = rand.nextDouble() * gridSize;
        }

        for (int x = 0; x < gridSize; x++) {
            for (int z = 0; z < gridSize; z++) {
                double[] distances = new double[numPoints];
                for (int i = 0; i < numPoints; i++) {
                    double dx = points[i][0] - x;
                    double dz = points[i][1] - z;
                    distances[i] = Math.sqrt(dx * dx + dz * dz);
                }
                Arrays.sort(distances);
                grid[x][z] = distances[1] - distances[0];
            }
        }

        // Normalize 0–1
        double min = Arrays.stream(grid).flatMapToDouble(Arrays::stream).min().orElse(0);
        double max = Arrays.stream(grid).flatMapToDouble(Arrays::stream).max().orElse(1);
        for (int x = 0; x < gridSize; x++) {
            for (int z = 0; z < gridSize; z++) {
                grid[x][z] = (grid[x][z] - min) / (max - min);
            }
        }
        return grid;
    }

    private double[][] sharpen(double[][] grid) {
        double[][] result = new double[gridSize][gridSize];
        for (int x = 0; x < gridSize; x++) {
            for (int z = 0; z < gridSize; z++) {
                result[x][z] = Math.pow(grid[x][z], power);
            }
        }
        return result;
    }

    private int[][] extractDarkest(double[][] grid) {
        int[][] mask = new int[gridSize][gridSize];
        double min = Arrays.stream(grid).flatMapToDouble(Arrays::stream).min().orElse(0);
        for (int x = 0; x < gridSize; x++) {
            for (int z = 0; z < gridSize; z++) {
                mask[x][z] = (grid[x][z] <= min + tolerance) ? 1 : 0;
            }
        }
        return mask;
    }
}


