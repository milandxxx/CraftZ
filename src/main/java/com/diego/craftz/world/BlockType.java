package com.diego.craftz.world;

import com.jme3.math.ColorRGBA;

/**
 * Tipos de bloque del mundo CraftZ.
 */
public enum BlockType {

    AIR(null, false),
    GRASS(new ColorRGBA(0.35f, 0.65f, 0.25f, 1f), true),
    DIRT(new ColorRGBA(0.45f, 0.3f, 0.18f, 1f), true),
    STONE(new ColorRGBA(0.5f, 0.5f, 0.52f, 1f), true),
    WOOD(new ColorRGBA(0.4f, 0.27f, 0.12f, 1f), true),
    LEAVES(new ColorRGBA(0.2f, 0.5f, 0.15f, 1f), true);

    private final ColorRGBA color;
    private final boolean solid;

    BlockType(ColorRGBA color, boolean solid) {
        this.color = color;
        this.solid = solid;
    }

    public ColorRGBA getColor() {
        return color;
    }

    public boolean isSolid() {
        return solid;
    }
}