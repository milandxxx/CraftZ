# CraftZ

Juego 3D en Java con Maven y jMonkeyEngine que combina la construcción por bloques de **Minecraft** con la atmósfera de supervivencia de **The Last of Us**.

Todo el código fue creado desde cero para este proyecto.

## Requisitos

- JDK 21
- Maven 3.9 o superior
- Conexión a internet la primera vez (para descargar jMonkeyEngine)

## Cómo ejecutar

Desde la carpeta raíz del proyecto (donde está `pom.xml`):

```bash
mvn compile
mvn exec:java
```

> Importante: ejecuta Maven desde la carpeta que contiene `pom.xml`, no desde `src`.

## Controles

| Tecla / Acción | Función |
|----------------|---------|
| W A S D        | Moverse |
| Mouse          | Mirar |
| Espacio        | Saltar |
| Clic izquierdo | Romper bloque (se guarda en el inventario) |
| Clic derecho   | Colocar bloque seleccionado (gasta uno del inventario) |
| 1 – 5          | Elegir bloque de la barra |

## Inventario y recursos

- El inventario empieza vacío: hay que romper bloques para tener con qué construir.
- Cada bloque roto se suma al inventario. Colocar un bloque gasta uno.
- La barra inferior muestra cada bloque y su cantidad, por ejemplo `[3 STONE x12]`. El seleccionado va entre corchetes.
- Los árboles dan **madera** (tronco) y **hojas** (copa).

## Estructura del proyecto

```
CraftZ/
├── pom.xml
├── README.md
└── src/main/java/com/diego/craftz/
    ├── CraftZ.java                   Punto de entrada (main)
    ├── core/
    │   └── CraftZApp.java            Aplicación jME: ventana, luz y ciclo principal
    ├── player/
    │   ├── PlayerController.java     Movimiento, salto, gravedad, colisión y cámara
    │   ├── BlockInteraction.java     Romper y colocar bloques con raycast (DDA)
    │   └── Inventory.java            Cantidad de cada tipo de bloque
    ├── ui/
    │   └── Hud.java                  Mira central y barra de bloques
    └── world/
        ├── BlockType.java            Tipos de bloque (pasto, tierra, piedra, madera, hojas)
        ├── Chunk.java                Porción del mundo de 16 x 64 x 16 bloques
        ├── TerrainGenerator.java     Terreno con ruido determinista y árboles
        └── World.java                Administración de chunks, mallas y cambios de bloques
```

## Estado actual

- [x] Ventana y cámara en primera persona
- [x] Movimiento, salto, gravedad y colisión con paredes
- [x] Generación de terreno por chunks
- [x] Mallas que solo dibujan caras expuestas al aire
- [x] Colocar y romper bloques
- [x] Mira central y barra de bloques con cantidades
- [x] Inventario y recolección de madera, hojas, piedra, tierra y pasto
- [x] Árboles en el terreno
- [ ] Crafteo de herramientas
- [ ] Infectados y supervivencia
- [ ] Día y noche
- [ ] Narrativa y misiones
- [ ] Menú de inicio y pantalla de pausa

## Hoja de ruta

1. **Crafteo:** combinar madera y piedra para crear herramientas y bloques nuevos.
2. **Menús:** pantalla de inicio y pausa.
3. **Supervivencia:** infectados, recursos escasos y día/noche.
4. **Narrativa:** misiones y progresión al estilo The Last of Us.
5. **Interfaz:** HUD de salud y de estado del jugador.

## Licencia

Proyecto personal de Diego. Sin licencia definida todavía.
