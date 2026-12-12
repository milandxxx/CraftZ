package com.diego.craftz.world;

/**
 * Porción cúbica del mundo de 16x64x16 bloques.
 */
public class Chunk {

    public static final int SIZE_X = 16;
    public static final int SIZE_Y = 64;
    public static final int SIZE_Z = 16;

    private final int chunkX;
    private final int chunkZ;
    private final BlockType[][][] blocks;

    public Chunk(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.blocks = new BlockType[SIZE_X][SIZE_Y][SIZE_Z];
        for (int x = 0; x < SIZE_X; x++) {
            for (int y = 0; y < SIZE_Y; y++) {
                for (int z = 0; z < SIZE_Z; z++) {
                    blocks[x][y][z] = BlockType.AIR;
                }
            }
        }
    }

    public BlockType get(int x, int y, int z) {
        if (!inBounds(x, y, z)) {
            return BlockType.AIR;
        }
        return blocks[x][y][z];
    }

    public void set(int x, int y, int z, BlockType type) {
        if (inBounds(x, y, z)) {
            blocks[x][y][z] = type;
        }
    }

    public boolean inBounds(int x, int y, int z) {
        return x >= 0 && x < SIZE_X && y >= 0 && y < SIZE_Y && z >= 0 && z < SIZE_Z;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }
}