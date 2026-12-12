<<<<<<< HEAD
<<<<<<< HEAD
\# CraftZ



Juego 3D en Java con Maven y jMonkeyEngine que combina la construcción por bloques de \*\*Minecraft\*\* con la atmósfera de supervivencia de \*\*The Last of Us\*\*.



Todo el código fue creado desde cero para este proyecto.



\## Requisitos



\- JDK 21

\- Maven 3.9 o superior

\- Conexión a internet la primera vez (para descargar jMonkeyEngine)



\## Cómo ejecutar



Desde la carpeta raíz del proyecto (donde está `pom.xml`):



```bash

mvn compile

mvn exec:java

```



> Importante: ejecuta Maven desde la carpeta que contiene `pom.xml`, no desde `src`.



\## Controles



| Tecla / Acción | Función |

|----------------|---------|

| W A S D        | Moverse |

| Mouse          | Mirar   |

| Espacio        | Saltar  |



\## Estructura del proyecto



```

CraftZ/

├── pom.xml

├── README.md

└── src/main/java/com/diego/craftz/

&#x20;   ├── CraftZ.java                 Punto de entrada (main)

&#x20;   ├── core/

&#x20;   │   └── CraftZApp.java          Aplicación jME: ventana, luz y ciclo principal

&#x20;   ├── player/

&#x20;   │   └── PlayerController.java   Movimiento, salto, gravedad y cámara en primera persona

&#x20;   └── world/

&#x20;       ├── BlockType.java          Tipos de bloque (pasto, tierra, piedra, madera, hojas)

&#x20;       ├── Chunk.java              Porción del mundo de 16 x 64 x 16 bloques

&#x20;       ├── TerrainGenerator.java   Generación del terreno con ruido determinista

&#x20;       └── World.java              Administración de chunks y mallas visuales

```



\## Estado actual



\- \[x] Ventana y cámara en primera persona

\- \[x] Movimiento, salto y gravedad

\- \[x] Generación de terreno por chunks

\- \[x] Mallas que solo dibujan caras expuestas al aire

\- \[ ] Colocar y romper bloques

\- \[ ] Inventario y crafteo

\- \[ ] Infectados y supervivencia

\- \[ ] Narrativa y menús (inicio y pausa)



\## Hoja de ruta



1\. \*\*Interacción con bloques:\*\* romper y colocar bloques con el mouse.

2\. \*\*Inventario y crafteo:\*\* recolectar madera, piedra y hojas para crear herramientas.

3\. \*\*Supervivencia:\*\* infectados, recursos escasos y día/noche.

4\. \*\*Narrativa:\*\* misiones y progresión al estilo The Last of Us.

5\. \*\*Interfaz:\*\* menú de inicio, pausa y HUD de salud.



\## Licencia



Proyecto personal de Diego. Sin licencia definida todavía.

=======
# CraftZ
>>>>>>> 63eec4d195d4995f96a35fac185c73c2cfb30909
=======
# CraftZ
>>>>>>> 63eec4d195d4995f96a35fac185c73c2cfb30909
