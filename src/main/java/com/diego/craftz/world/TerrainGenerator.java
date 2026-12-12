package com.diego.craftz.world;

import java.util.Random;

/**
 * Genera el terreno de cada chunk con ruido simple (sin dependencias externas).
 */
public class TerrainGenerator {

    private static final int BASE_HEIGHT = 20;
    private static final int HEIGHT_VARIATION = 12;

    private final long seed;

    public TerrainGenerator(long seed) {
        this.seed = seed;
    }

    /**
     * Rellena un chunk con terreno: piedra, tierra y pasto en la superficie.
     */
    public void fill(Chunk chunk) {
        for (int x = 0; x < Chunk.SIZE_X; x++) {
            for (int z = 0; z < Chunk.SIZE_Z; z++) {
                int worldX = chunk.getChunkX() * Chunk.SIZE_X + x;
                int worldZ = chunk.getChunkZ() * Chunk.SIZE_Z + z;
                int height = heightAt(worldX, worldZ);

                for (int y = 0; y < Chunk.SIZE_Y; y++) {
                    if (y > height) {
                        break;
                    }
                    if (y == height) {
                        chunk.set(x, y, z, BlockType.GRASS);
                    } else if (y > height - 4) {
                        chunk.set(x, y, z, BlockType.DIRT);
                    } else {
                        chunk.set(x, y, z, BlockType.STONE);
                    }
                }
            }
        }
    }

    /**
     * Altura del terreno en una coordenada del mundo, usando ruido de valor suavizado.
     */
    public int heightAt(int worldX, int worldZ) {
        double n = smoothNoise(worldX / 24.0, worldZ / 24.0);
        return BASE_HEIGHT + (int) Math.round(n * HEIGHT_VARIATION);
    }

    private double smoothNoise(double x, double z) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double fx = x - x0;
        double fz = z - z0;

        double a = hash(x0, z0);
        double b = hash(x0 + 1, z0);
        double c = hash(x0, z0 + 1);
        double d = hash(x0 + 1, z0 + 1);

        double u = fade(fx);
        double v = fade(fz);

        double top = a + (b - a) * u;
        double bottom = c + (d - c) * u;
        return top + (bottom - top) * v;
    }

    private double fade(double t) {
        return t * t * (3 - 2 * t);
    }

    private double hash(int x, int z) {
        long h = seed ^ (x * 374761393L) ^ (z * 668265263L);
        h = (h ^ (h >>> 13)) * 1274126177L;
        h = h ^ (h >>> 16);
        Random r = new Random(h);
        return r.nextDouble();
    }
}