package com.diego.craftz.player;

import com.diego.craftz.world.World;
import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;

/**
 * Controla al jugador en primera persona: movimiento, salto, gravedad y colisión con bloques.
 */
public class PlayerController {

    private static final float WALK_SPEED = 5f;
    private static final float GRAVITY = 25f;
    private static final float JUMP_FORCE = 9f;
    private static final float EYE_HEIGHT = 1.7f;
    private static final float MOUSE_SENSITIVITY = 1.2f;
    private static final float RADIUS = 0.3f;

    private final SimpleApplication app;
    private final World world;

    private final Vector3f position = new Vector3f();
    private final Vector3f velocity = new Vector3f();
    private boolean onGround = false;

    private boolean forward, backward, left, right;

    private float yaw = 0f;
    private float pitch = 0f;

    public PlayerController(SimpleApplication app, World world) {
        this.app = app;
        this.world = world;
        setupInput();
    }

    public void spawn(Vector3f start) {
        this.position.set(start);
        app.getCamera().setLocation(position.add(0, EYE_HEIGHT, 0));
    }

    /** Posición de los pies del jugador. */
    public Vector3f getPosition() {
        return position;
    }

    private void setupInput() {
        app.getInputManager().addMapping("Forward", new KeyTrigger(KeyInput.KEY_W));
        app.getInputManager().addMapping("Backward", new KeyTrigger(KeyInput.KEY_S));
        app.getInputManager().addMapping("Left", new KeyTrigger(KeyInput.KEY_A));
        app.getInputManager().addMapping("Right", new KeyTrigger(KeyInput.KEY_D));
        app.getInputManager().addMapping("Jump", new KeyTrigger(KeyInput.KEY_SPACE));
        app.getInputManager().addMapping("LookLeft", new MouseAxisTrigger(MouseInput.AXIS_X, false));
        app.getInputManager().addMapping("LookRight", new MouseAxisTrigger(MouseInput.AXIS_X, true));
        app.getInputManager().addMapping("LookUp", new MouseAxisTrigger(MouseInput.AXIS_Y, false));
        app.getInputManager().addMapping("LookDown", new MouseAxisTrigger(MouseInput.AXIS_Y, true));

        app.getInputManager().addListener(actionListener,
                "Forward", "Backward", "Left", "Right", "Jump");
        app.getInputManager().addListener(lookListener,
                "LookLeft", "LookRight", "LookUp", "LookDown");
        app.getInputManager().setCursorVisible(false);
    }

    private final ActionListener actionListener = (name, isPressed, tpf) -> {
        switch (name) {
            case "Forward" -> forward = isPressed;
            case "Backward" -> backward = isPressed;
            case "Left" -> left = isPressed;
            case "Right" -> right = isPressed;
            case "Jump" -> {
                if (isPressed && onGround) {
                    velocity.y = JUMP_FORCE;
                    onGround = false;
                }
            }
            default -> { }
        }
    };

    private final AnalogListener lookListener = (name, value, tpf) -> {
        switch (name) {
            case "LookLeft" -> yaw += value * MOUSE_SENSITIVITY;
            case "LookRight" -> yaw -= value * MOUSE_SENSITIVITY;
            case "LookUp" -> pitch += value * MOUSE_SENSITIVITY;
            case "LookDown" -> pitch -= value * MOUSE_SENSITIVITY;
            default -> { }
        }
        pitch = FastMath.clamp(pitch, -FastMath.HALF_PI + 0.1f, FastMath.HALF_PI - 0.1f);

        Quaternion rot = new Quaternion();
        rot.fromAngles(pitch, yaw, 0f);
        app.getCamera().setRotation(rot);
    };

    public void update(float tpf) {
        applyGravity(tpf);
        applyMovement(tpf);
        app.getCamera().setLocation(position.add(0, EYE_HEIGHT, 0));
    }

    private void applyGravity(float tpf) {
        velocity.y -= GRAVITY * tpf;
        position.y += velocity.y * tpf;

        int wx = FastMath.floor(position.x);
        int wz = FastMath.floor(position.z);
        int groundY = world.groundHeight(wx, wz);
        float floorLevel = groundY + 1f;

        if (position.y <= floorLevel) {
            position.y = floorLevel;
            velocity.y = 0;
            onGround = true;
        } else {
            onGround = false;
        }
    }

    private void applyMovement(float tpf) {
        Vector3f camDir = app.getCamera().getDirection().clone();
        camDir.y = 0;
        camDir.normalizeLocal();
        Vector3f camLeft = app.getCamera().getLeft().clone();
        camLeft.y = 0;
        camLeft.normalizeLocal();

        Vector3f move = new Vector3f();
        if (forward) move.addLocal(camDir);
        if (backward) move.subtractLocal(camDir);
        if (left) move.addLocal(camLeft);
        if (right) move.subtractLocal(camLeft);

        if (move.lengthSquared() > 0) {
            move.normalizeLocal().multLocal(WALK_SPEED * tpf);

            // Se mueve por ejes separados para poder deslizarse junto a una pared.
            float nx = position.x + move.x;
            if (!isBlocked(nx, position.z)) {
                position.x = nx;
            }
            float nz = position.z + move.z;
            if (!isBlocked(position.x, nz)) {
                position.z = nz;
            }
        }
    }

    /** True si el cuerpo del jugador en (x, z) choca con un bloque sólido. */
    private boolean isBlocked(float x, float z) {
        int baseY = FastMath.floor(position.y);
        for (int i = 0; i < 4; i++) {
            float ox = (i & 1) == 0 ? -RADIUS : RADIUS;
            float oz = (i & 2) == 0 ? -RADIUS : RADIUS;
            int cx = FastMath.floor(x + ox);
            int cz = FastMath.floor(z + oz);
            for (int dy = 0; dy <= 1; dy++) {
                if (world.getBlock(cx, baseY + dy, cz).isSolid()) {
                    return true;
                }
            }
        }
        return false;
    }
}