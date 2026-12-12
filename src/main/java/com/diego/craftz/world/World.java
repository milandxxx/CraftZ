package com.diego.craftz.world;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mundo voxel de CraftZ. Administra chunks y su malla visual.
 */
public class World {

    /** Radio en chunks que se mantiene cargado alrededor del jugador. */
    private static final int VIEW_RADIUS = 3;

    private final Node worldNode;
    private final AssetManager assetManager;
    private final TerrainGenerator generator;
    private final Map<String, Chunk> chunks = new HashMap<>();
    private final Map<String, Node> chunkNodes = new HashMap<>();
    private final Map<BlockType, Material> materials = new HashMap<>();

    public World(Node rootNode, AssetManager assetManager) {
        this.worldNode = new Node("World");
        rootNode.attachChild(worldNode);
        this.assetManager = assetManager;
        this.generator = new TerrainGenerator(1234567L);
        createMaterials();
    }

    private void createMaterials() {
        for (BlockType type : BlockType.values()) {
            if (type == BlockType.AIR) {
                continue;
            }
            Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setColor("Color", type.getColor());
            materials.put(type, mat);
        }
    }

    /** Genera los chunks iniciales alrededor del origen. */
    public void generate() {
        for (int cx = -VIEW_RADIUS; cx <= VIEW_RADIUS; cx++) {
            for (int cz = -VIEW_RADIUS; cz <= VIEW_RADIUS; cz++) {
                loadChunk(cx, cz);
            }
        }
    }

    /** Carga los chunks cercanos a la posición de la cámara. */
    public void update(Vector3f position) {
        int cx = Math.floorDiv((int) Math.floor(position.x), Chunk.SIZE_X);
        int cz = Math.floorDiv((int) Math.floor(position.z), Chunk.SIZE_Z);
        for (int dx = -VIEW_RADIUS; dx <= VIEW_RADIUS; dx++) {
            for (int dz = -VIEW_RADIUS; dz <= VIEW_RADIUS; dz++) {
                String key = key(cx + dx, cz + dz);
                if (!chunks.containsKey(key)) {
                    loadChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private void loadChunk(int cx, int cz) {
        String key = key(cx, cz);
        if (chunks.containsKey(key)) {
            return;
        }
        Chunk chunk = new Chunk(cx, cz);
        generator.fill(chunk);
        chunks.put(key, chunk);
        buildMesh(chunk, key);
    }

    /**
     * Construye una malla simple por cada tipo de bloque del chunk.
     * Solo se generan caras expuestas al aire.
     */
    private void buildMesh(Chunk chunk, String key) {
        Node chunkNode = new Node("chunk_" + key);
        worldNode.attachChild(chunkNode);
        chunkNodes.put(key, chunkNode);

        for (BlockType type : BlockType.values()) {
            if (type == BlockType.AIR) {
                continue;
            }
            Mesh mesh = buildMeshForType(chunk, type);
            if (mesh.getVertexCount() == 0) {
                continue;
            }
            Geometry geo = new Geometry(type.name() + "_" + key, mesh);
            geo.setMaterial(materials.get(type));
            chunkNode.attachChild(geo);
        }
    }

    /** Vuelve a construir la malla de un chunk que cambió. */
    private void rebuildChunk(int cx, int cz) {
        String key = key(cx, cz);
        Chunk chunk = chunks.get(key);
        if (chunk == null) {
            return;
        }
        Node old = chunkNodes.remove(key);
        if (old != null) {
            old.removeFromParent();
        }
        buildMesh(chunk, key);
    }

    /**
     * Cambia un bloque en coordenadas del mundo y actualiza la malla afectada.
     * Si el bloque está en el borde del chunk, también se actualiza el vecino.
     */
    public void setBlock(int wx, int wy, int wz, BlockType type) {
        int cx = Math.floorDiv(wx, Chunk.SIZE_X);
        int cz = Math.floorDiv(wz, Chunk.SIZE_Z);
        Chunk chunk = chunks.get(key(cx, cz));
        if (chunk == null) {
            return;
        }

        int lx = Math.floorMod(wx, Chunk.SIZE_X);
        int lz = Math.floorMod(wz, Chunk.SIZE_Z);
        if (!chunk.inBounds(lx, wy, lz)) {
            return;
        }
        chunk.set(lx, wy, lz, type);

        rebuildChunk(cx, cz);
        if (lx == 0) {
            rebuildChunk(cx - 1, cz);
        }
        if (lx == Chunk.SIZE_X - 1) {
            rebuildChunk(cx + 1, cz);
        }
        if (lz == 0) {
            rebuildChunk(cx, cz - 1);
        }
        if (lz == Chunk.SIZE_Z - 1) {
            rebuildChunk(cx, cz + 1);
        }
    }

    private Mesh buildMeshForType(Chunk chunk, BlockType type) {
        List<Vector3f> verts = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        for (int x = 0; x < Chunk.SIZE_X; x++) {
            for (int y = 0; y < Chunk.SIZE_Y; y++) {
                for (int z = 0; z < Chunk.SIZE_Z; z++) {
                    if (chunk.get(x, y, z) != type) {
                        continue;
                    }
                    addExposedFaces(chunk, x, y, z, verts, indices);
                }
            }
        }

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, toFloatArray(verts));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, toIntArray(indices));
        mesh.updateBound();
        return mesh;
    }

    private void addExposedFaces(Chunk chunk, int x, int y, int z,
                                 List<Vector3f> verts, List<Integer> indices) {
        int[][] dirs = {
            {1, 0, 0}, {-1, 0, 0},
            {0, 1, 0}, {0, -1, 0},
            {0, 0, 1}, {0, 0, -1}
        };
        for (int[] d : dirs) {
            if (chunk.get(x + d[0], y + d[1], z + d[2]) == BlockType.AIR) {
                addQuad(x, y, z, d, verts, indices);
            }
        }
    }

    private void addQuad(int x, int y, int z, int[] d,
                         List<Vector3f> verts, List<Integer> indices) {
        float fx = x + 0.5f + d[0] * 0.5f;
        float fy = y + 0.5f + d[1] * 0.5f;
        float fz = z + 0.5f + d[2] * 0.5f;
        float s = 0.5f;

        Vector3f[] quad;
        if (d[0] != 0) {
            quad = new Vector3f[]{
                new Vector3f(fx, fy - s, fz - s), new Vector3f(fx, fy + s, fz - s),
                new Vector3f(fx, fy + s, fz + s), new Vector3f(fx, fy - s, fz + s)
            };
        } else if (d[1] != 0) {
            quad = new Vector3f[]{
                new Vector3f(fx - s, fy, fz - s), new Vector3f(fx + s, fy, fz - s),
                new Vector3f(fx + s, fy, fz + s), new Vector3f(fx - s, fy, fz + s)
            };
        } else {
            quad = new Vector3f[]{
                new Vector3f(fx - s, fy - s, fz), new Vector3f(fx + s, fy - s, fz),
                new Vector3f(fx + s, fy + s, fz), new Vector3f(fx - s, fy + s, fz)
            };
        }

        int base = verts.size();
        for (Vector3f v : quad) {
            verts.add(v);
        }
        indices.add(base);
        indices.add(base + 1);
        indices.add(base + 2);
        indices.add(base);
        indices.add(base + 2);
        indices.add(base + 3);
    }

    private float[] toFloatArray(List<Vector3f> verts) {
        float[] arr = new float[verts.size() * 3];
        for (int i = 0; i < verts.size(); i++) {
            Vector3f v = verts.get(i);
            arr[i * 3] = v.x;
            arr[i * 3 + 1] = v.y;
            arr[i * 3 + 2] = v.z;
        }
        return arr;
    }

    private int[] toIntArray(List<Integer> list) {
        int[] arr = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }

    private String key(int cx, int cz) {
        return cx + "_" + cz;
    }

    /** Devuelve el tipo de bloque en coordenadas del mundo. */
    public BlockType getBlock(int wx, int wy, int wz) {
        int cx = Math.floorDiv(wx, Chunk.SIZE_X);
        int cz = Math.floorDiv(wz, Chunk.SIZE_Z);
        Chunk c = chunks.get(key(cx, cz));
        if (c == null) {
            return BlockType.AIR;
        }
        return c.get(Math.floorMod(wx, Chunk.SIZE_X), wy, Math.floorMod(wz, Chunk.SIZE_Z));
    }

    /** Altura del suelo (bloque sólido más alto) en coordenadas del mundo. */
    public int groundHeight(int wx, int wz) {
        for (int y = Chunk.SIZE_Y - 1; y >= 0; y--) {
            if (getBlock(wx, y, wz).isSolid()) {
                return y;
            }
        }
        return 0;
    }
}