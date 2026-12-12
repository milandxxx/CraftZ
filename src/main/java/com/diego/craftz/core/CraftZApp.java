package com.diego.craftz.core;

import com.jme3.app.SimpleApplication;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.light.DirectionalLight;
import com.jme3.light.AmbientLight;
import com.jme3.system.AppSettings;
import com.diego.craftz.world.World;
import com.diego.craftz.player.PlayerController;

/**
 * Aplicación principal de CraftZ (jMonkeyEngine).
 * Inicializa el mundo, la luz, la cámara y el jugador.
 */
public class CraftZApp extends SimpleApplication {

    private World world;
    private PlayerController player;

    public CraftZApp() {
        super();
    }

    /**
     * Arranca la aplicación con la configuración de ventana.
     */
    public void start() {
        AppSettings settings = new AppSettings(true);
        settings.setTitle("CraftZ");
        settings.setResolution(1280, 720);
        settings.setVSync(true);
        settings.setSamples(4);
        setSettings(settings);
        setShowSettings(false);
        super.start();
    }

    @Override
    public void simpleInitApp() {
        flyCam.setEnabled(false);
        viewPort.setBackgroundColor(new ColorRGBA(0.55f, 0.7f, 0.9f, 1f));

        setupLights();

        world = new World(rootNode, assetManager);
        world.generate();

        player = new PlayerController(this, world);
        player.spawn(new Vector3f(0, 40, 0));
    }

    private void setupLights() {
        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-0.5f, -1f, -0.3f).normalizeLocal());
        sun.setColor(ColorRGBA.White.mult(1.0f));
        rootNode.addLight(sun);

        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White.mult(0.35f));
        rootNode.addLight(ambient);
    }

    @Override
    public void simpleUpdate(float tpf) {
        if (player != null) {
            player.update(tpf);
        }
        if (world != null) {
            world.update(cam.getLocation());
        }
    }
}