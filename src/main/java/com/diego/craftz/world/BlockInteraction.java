package com.diego.craftz.player;

import com.diego.craftz.world.BlockType;
import com.diego.craftz.world.World;
import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;

/**
 * Permite romper y colocar bloques apuntando con el centro de la pantalla.
 * Recorre los voxels desde la cámara (algoritmo DDA) hasta un alcance máximo.
 *
 * Controles:
 *  - Clic izquierdo: romper bloque
 *  - Clic derecho: colocar bloque seleccionado
 *  - Teclas 1-5: elegir bloque de la barra
 */
public class BlockInteraction implements ActionListener {

    private static final float REACH = 6f;

    private static final BlockType[] HOTBAR = {
        BlockType.GRASS, BlockType.DIRT, BlockType.STONE, BlockType.WOOD, BlockType.LEAVES
    };

    private final SimpleApplication app;
    private final World world;
    private final PlayerController player;

    private int selectedSlot = 2;

    /** Bloque sólido apuntado por el último raycast. */
    private final int[] hit = new int[3];
    /** Celda de aire justo antes del bloque apuntado (donde se colocaría uno nuevo). */
    private final int[] before = new int[3];

    public BlockInteraction(SimpleApplication app, World world, PlayerController player) {
        this.app = app;
        this.world = world;
        this.player = player;
        setupInput();
    }

    private void setupInput() {
        app.getInputManager().addMapping("Break", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        app.getInputManager().addMapping("Place", new MouseButtonTrigger(MouseInput.BUTTON_RIGHT));
        app.getInputManager().addMapping("Slot1", new KeyTrigger(KeyInput.KEY_1));
        app.getInputManager().addMapping("Slot2", new KeyTrigger(KeyInput.KEY_2));
        app.getInputManager().addMapping("Slot3", new KeyTrigger(KeyInput.KEY_3));
        app.getInputManager().addMapping("Slot4", new KeyTrigger(KeyInput.KEY_4));
        app.getInputManager().addMapping("Slot5", new KeyTrigger(KeyInput.KEY_5));

        app.getInputManager().addListener(this,
                "Break", "Place", "Slot1", "Slot2", "Slot3", "Slot4", "Slot5");
    }

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (!isPressed) {
            return;
        }
        switch (name) {
            case "Break" -> breakBlock();
            case "Place" -> placeBlock();
            case "Slot1" -> selectSlot(0);
            case "Slot2" -> selectSlot(1);
            case "Slot3" -> selectSlot(2);
            case "Slot4" -> selectSlot(3);
            case "Slot5" -> selectSlot(4);
            default -> { }
        }
    }

    private void selectSlot(int slot) {
        selectedSlot = slot;
        System.out.println("Bloque seleccionado: " + HOTBAR[selectedSlot]);
    }

    private void breakBlock() {
        if (castRay()) {
            world.setBlock(hit[0], hit[1], hit[2], BlockType.AIR);
        }
    }

    private void placeBlock() {
        if (!castRay()) {
            return;
        }
        // No colocar sobre el mismo bloque que apuntamos ni dentro del jugador.
        if (before[0] == hit[0] && before[1] == hit[1] && before[2] == hit[2]) {
            return;
        }
        if (isPlayerCell(before[0], before[1], before[2])) {
            return;
        }
        if (world.getBlock(before[0], before[1], before[2]) != BlockType.AIR) {
            return;
        }
        world.setBlock(before[0], before[1], before[2], HOTBAR[selectedSlot]);
    }

    /** Recorre los voxels desde la cámara; devuelve true si toca un bloque sólido. */
    private boolean castRay() {
        Vector3f origin = app.getCamera().getLocation();
        Vector3f dir = app.getCamera().getDirection();

        int x = FastMath.floor(origin.x);
        int y = FastMath.floor(origin.y);
        int z = FastMath.floor(origin.z);

        int sx = dir.x >= 0 ? 1 : -1;
        int sy = dir.y >= 0 ? 1 : -1;
        int sz = dir.z >= 0 ? 1 : -1;

        float tMaxX = firstT(origin.x, x, dir.x, sx);
        float tMaxY = firstT(origin.y, y, dir.y, sy);
        float tMaxZ = firstT(origin.z, z, dir.z, sz);

        float tDeltaX = dir.x == 0f ? Float.POSITIVE_INFINITY : Math.abs(1f / dir.x);
        float tDeltaY = dir.y == 0f ? Float.POSITIVE_INFINITY : Math.abs(1f / dir.y);
        float tDeltaZ = dir.z == 0f ? Float.POSITIVE_INFINITY : Math.abs(1f / dir.z);

        int px = x;
        int py = y;
        int pz = z;
        float dist = 0f;

        while (dist <= REACH) {
            if (world.getBlock(x, y, z).isSolid()) {
                hit[0] = x;
                hit[1] = y;
                hit[2] = z;
                before[0] = px;
                before[1] = py;
                before[2] = pz;
                return true;
            }

            px = x;
            py = y;
            pz = z;

            if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                dist = tMaxX;
                tMaxX += tDeltaX;
                x += sx;
            } else if (tMaxY < tMaxZ) {
                dist = tMaxY;
                tMaxY += tDeltaY;
                y += sy;
            } else {
                dist = tMaxZ;
                tMaxZ += tDeltaZ;
                z += sz;
            }
        }
        return false;
    }

    /** Distancia en t hasta la primera frontera de celda en un eje. */
    private float firstT(float origin, int cell, float dir, int step) {
        if (dir == 0f) {
            return Float.POSITIVE_INFINITY;
        }
        float boundary = step > 0 ? cell + 1 : cell;
        return (boundary - origin) / dir;
    }

    /** True si la celda ocupa al jugador (pies o cabeza). */
    private boolean isPlayerCell(int x, int y, int z) {
        Vector3f p = player.getPosition();
        int fx = FastMath.floor(p.x);
        int fy = FastMath.floor(p.y);
        int fz = FastMath.floor(p.z);
        return x == fx && z == fz && (y == fy || y == fy + 1);
    }
}
