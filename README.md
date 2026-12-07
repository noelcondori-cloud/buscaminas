# Buscaminas en Java

Proyecto final de **SIS-211 Estructuras de Datos**.

Es un Buscaminas con interfaz gráfica (Java Swing). El jugador debe descubrir todas las casillas libres sin pisar ninguna mina. Las estructuras de datos y los algoritmos de ordenamiento están **implementados desde cero**, sin usar `java.util.ArrayList`, `Stack`, `LinkedList` ni `Collections.sort`.

![Partida en curso](docs/capturas/01_jugando.png)

## Características

- Tres niveles: **Fácil** (9×9, 10 minas), **Medio** (16×16, 40), **Difícil** (16×30, 99), además de un tablero **personalizado** con validación de datos.
- El primer clic nunca es una mina: las minas se colocan después y evitan esa casilla y sus 8 vecinas.
- Banderas con clic derecho, **cronómetro** y contador de jugadas.
- **Deshacer** ilimitado (Ctrl+Z), incluso la jugada que te hizo perder. Cada uso resta puntos.
- Dos algoritmos de expansión que se pueden elegir en el menú: **recursivo (DFS)** e **iterativo con cola (BFS)**.
- **Ranking** filtrable por dificultad y ordenable por tiempo, puntaje, nombre o fecha. La ventana muestra qué algoritmo ordenó la tabla y cuánto tardó.
- **Historial** de todas las partidas, ganadas y perdidas, guardado en `partidas.txt`.
- Manejo de errores: datos inválidos, archivo dañado (las líneas corruptas se ignoran) y errores de lectura o escritura.

## Estructuras de datos

| Estructura | Clase | Dónde se usa |
|---|---|---|
| **Matriz bidimensional** | `Casilla[][]` en `Tablero` | Representa el tablero de juego |
| **Pila** (LIFO) | `estructuras.Pila` | Movimientos realizados, para deshacer en orden inverso |
| **Cola** (FIFO) | `estructuras.Cola` | Casillas pendientes de descubrir en la expansión BFS |
| **Lista enlazada** | `estructuras.ListaEnlazada` | Historial de partidas, ranking y casillas afectadas por cada jugada |

## Algoritmos

| Algoritmo | Dónde | Tiempo | Espacio |
|---|---|---|---|
| **QuickSort** (recursivo) | Ranking por tiempo y por nombre | O(n log n) promedio, O(n²) peor caso | O(log n) |
| **MergeSort** (recursivo, estable) | Ranking por puntaje y por fecha | O(n log n) | O(n) |
| **Expansión recursiva DFS** | `Tablero.revelarRecursivo` | O(f·c) | O(f·c) (pila de llamadas) |
| **Expansión iterativa BFS** | `Tablero.revelarConCola` | O(f·c) | O(f·c) (cola) |
| Colocar minas y contar vecinas | `Tablero.colocarMinas` | O(f·c) | O(1) |
| Deshacer | `Juego.deshacer` | O(k), k = casillas de la jugada | O(1) |

**Recursividad.** Cuando se revela una casilla con 0 minas alrededor, `revelarRecursivo` se llama a sí misma para sus 8 vecinas.
- **Casos base:** la posición está fuera del tablero, la casilla ya fue revelada, tiene bandera, tiene mina, o tiene un número mayor que 0.
- **Caso recursivo:** la casilla tiene 0 minas vecinas.

## Arquitectura (MVC)

```mermaid
flowchart LR
    U([Jugador]) -->|clics / menú| V
    subgraph vista["vista (Swing)"]
        V[VentanaPrincipal] --- P[PanelTablero]
        V --- D[DialogoPuntajes]
    end
    subgraph controlador
        C[ControladorJuego]
    end
    subgraph modelo
        J[Juego] --> T[Tablero<br/>Casilla matriz]
        J --> PI[(Pila de<br/>Movimientos)]
        T --> CO[(Cola BFS)]
        R[Ranking] --> QS[QuickSort]
        R --> MS[MergeSort]
    end
    subgraph persistencia
        RP[RepositorioPartidas] --> F[(partidas.txt)]
    end
    V -->|OyenteJuego| C
    C -->|actualiza| V
    C --> J
    C --> R
    C --> RP
```

La vista solo conoce las interfaces `OyenteJuego` y `ProveedorPuntajes`, y el controlador las implementa. El modelo no depende de Swing, así que se puede probar sin abrir ventanas.

### Paquetes

```
src/buscaminas/
├── Main.java                 punto de entrada
├── estructuras/              Pila, Cola, ListaEnlazada (genéricas, propias)
├── algoritmos/               QuickSort, MergeSort
├── modelo/                   Casilla, Tablero, Juego, Dificultad, Movimiento,
│                             RegistroPartida, Ranking, CriterioOrden, ...
├── persistencia/             RepositorioPartidas, PersistenciaException
├── vista/                    VentanaPrincipal, PanelTablero, DialogoPuntajes,
│                             OyenteJuego, ProveedorPuntajes
└── controlador/              ControladorJuego
test/buscaminas/pruebas/      PruebasBuscaminas (29 pruebas)
```

## Requisitos

- **JDK 8 o superior** (probado con JDK 21). No necesita librerías externas.

## Compilar y ejecutar

**Windows**
```bat
compilar.bat
ejecutar.bat
```

**Linux / macOS**
```bash
./compilar.sh
./ejecutar.sh
```

**A mano**
```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin buscaminas.Main
```

**En un IDE** (NetBeans, IntelliJ, Eclipse o VS Code): abre la carpeta como proyecto Java con `src` como carpeta de fuentes y ejecuta `buscaminas.Main`.

## Pruebas

```bash
./pruebas.sh        # Windows: pruebas.bat
```

Son 29 pruebas sin dependencias externas. Cubren las estructuras (pila, cola, lista), el ordenamiento (incluida la estabilidad de MergeSort), que el primer clic sea seguro, que la expansión recursiva y la iterativa den el mismo resultado, el deshacer, el puntaje, las validaciones y la lectura de archivos dañados.

```
  [OK]    Pila: LIFO
  [OK]    Tablero: recursivo y Cola revelan lo mismo
  [OK]    Juego: deshacer revierte la derrota
  ...
Resultado: 29 aprobadas, 0 fallidas.
```

## Cómo jugar

| Acción | Control |
|---|---|
| Revelar casilla | Clic izquierdo |
| Poner o quitar bandera | Clic derecho |
| Deshacer | Ctrl+Z o botón *Deshacer* |
| Nuevo juego | F2 |
| Cambiar dificultad | Alt+1 / Alt+2 / Alt+3 o menú *Juego* |
| Ranking e historial | Ctrl+R |
| Cambiar algoritmo de expansión | Menú *Opciones* |

**Puntaje** = minas × 100 − segundos × 5 − usos de deshacer × 100 (mínimo 10).

## Capturas

| Partida perdida | Ranking |
|---|---|
| ![Perdido](docs/capturas/02_perdido.png) | ![Ranking](docs/capturas/03_ranking.png) |
