package buscaminas.modelo;

import buscaminas.estructuras.Cola;
import buscaminas.estructuras.ListaEnlazada;

import java.util.Random;

/**
 * Tablero del Buscaminas, representado con una matriz bidimensional de casillas.
 *
 * <p>Contiene los dos algoritmos de expansión:</p>
 * <ul>
 *   <li>{@link #revelarRecursivo}: DFS recursivo.</li>
 *   <li>{@link #revelarConCola}: BFS iterativo con una {@link Cola}.</li>
 * </ul>
 */
public class Tablero {

    /** Desplazamientos hacia las 8 casillas vecinas. */
    private static final int[] DF = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DC = {-1, 0, 1, -1, 1, -1, 0, 1};

    private final int filas;
    private final int columnas;
    private final int totalMinas;
    private final Casilla[][] casillas;
    private final Random aleatorio;
    private boolean minasColocadas;
    private int libresReveladas;

    public Tablero(int filas, int columnas, int totalMinas) {
        this(filas, columnas, totalMinas, new Random());
    }

    /**
     * @param aleatorio generador de números aleatorios (permite pruebas reproducibles)
     * @throws IllegalArgumentException si las dimensiones o la cantidad de minas no son válidas
     */
    public Tablero(int filas, int columnas, int totalMinas, Random aleatorio) {
        if (filas <= 0 || columnas <= 0) {
            throw new IllegalArgumentException("Las dimensiones del tablero deben ser positivas");
        }
        if (totalMinas <= 0 || totalMinas >= filas * columnas) {
            throw new IllegalArgumentException("Cantidad de minas inválida: " + totalMinas);
        }
        this.filas = filas;
        this.columnas = columnas;
        this.totalMinas = totalMinas;
        this.aleatorio = aleatorio;
        this.casillas = new Casilla[filas][columnas];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                casillas[f][c] = new Casilla(f, c);
            }
        }
    }

    // ------------------------------------------------------------------
    // Colocación de minas
    // ------------------------------------------------------------------

    /**
     * Coloca las minas al azar evitando la casilla del primer clic y, si caben,
     * sus 8 vecinas. Así el primer clic nunca pierde.
     */
    public void colocarMinas(int filaSegura, int columnaSegura) {
        if (minasColocadas) {
            throw new IllegalStateException("Las minas ya fueron colocadas");
        }
        validarPosicion(filaSegura, columnaSegura);
        int zona = 1 + contarVecinasDentro(filaSegura, columnaSegura);
        boolean protegerVecinas = totalMinas <= filas * columnas - zona;

        int colocadas = 0;
        while (colocadas < totalMinas) {
            int f = aleatorio.nextInt(filas);
            int c = aleatorio.nextInt(columnas);
            boolean esSegura = protegerVecinas
                    ? Math.abs(f - filaSegura) <= 1 && Math.abs(c - columnaSegura) <= 1
                    : f == filaSegura && c == columnaSegura;
            if (!casillas[f][c].tieneMina() && !esSegura) {
                casillas[f][c].setMina(true);
                colocadas++;
            }
        }
        calcularAdyacentes();
        minasColocadas = true;
    }

    /**
     * Coloca las minas en posiciones fijas. Se usa en las pruebas para tener
     * tableros conocidos.
     *
     * @param posiciones arreglo de pares {fila, columna}
     */
    public void colocarMinasEn(int[][] posiciones) {
        if (minasColocadas) {
            throw new IllegalStateException("Las minas ya fueron colocadas");
        }
        if (posiciones == null || posiciones.length != totalMinas) {
            throw new IllegalArgumentException("Se esperaban " + totalMinas + " posiciones de minas");
        }
        for (int[] p : posiciones) {
            validarPosicion(p[0], p[1]);
            if (casillas[p[0]][p[1]].tieneMina()) {
                throw new IllegalArgumentException("Mina repetida en (" + p[0] + "," + p[1] + ")");
            }
            casillas[p[0]][p[1]].setMina(true);
        }
        calcularAdyacentes();
        minasColocadas = true;
    }

    /** Recorre la matriz y cuenta las minas vecinas de cada casilla. O(filas·columnas). */
    private void calcularAdyacentes() {
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                int cuenta = 0;
                for (int k = 0; k < 8; k++) {
                    int nf = f + DF[k];
                    int nc = c + DC[k];
                    if (estaDentro(nf, nc) && casillas[nf][nc].tieneMina()) {
                        cuenta++;
                    }
                }
                casillas[f][c].setMinasAdyacentes(cuenta);
            }
        }
    }

    private int contarVecinasDentro(int f, int c) {
        int cuenta = 0;
        for (int k = 0; k < 8; k++) {
            if (estaDentro(f + DF[k], c + DC[k])) {
                cuenta++;
            }
        }
        return cuenta;
    }

    // ------------------------------------------------------------------
    // Revelar casillas
    // ------------------------------------------------------------------

    /**
     * Revela una casilla. Si es la primera jugada, antes coloca las minas.
     * Si la casilla no tiene minas alrededor, se expanden sus vecinas con el
     * algoritmo indicado.
     *
     * @return lista con todas las casillas que pasaron a estar reveladas
     *         (vacía si la casilla ya estaba revelada o marcada)
     */
    public ListaEnlazada<Casilla> revelar(int fila, int columna, ModoExpansion modo) {
        validarPosicion(fila, columna);
        if (!minasColocadas) {
            colocarMinas(fila, columna);
        }
        ListaEnlazada<Casilla> reveladas = new ListaEnlazada<>();
        Casilla casilla = casillas[fila][columna];
        if (!casilla.estaOculta()) {
            return reveladas;
        }
        if (casilla.tieneMina()) {
            casilla.setEstado(Casilla.Estado.REVELADA);
            reveladas.agregarAlFinal(casilla);
            return reveladas;
        }
        if (modo == ModoExpansion.COLA) {
            revelarConCola(fila, columna, reveladas);
        } else {
            revelarRecursivo(fila, columna, reveladas);
        }
        return reveladas;
    }

    /**
     * Expansión recursiva (búsqueda en profundidad).
     *
     * <p><b>Casos base</b> (la recursión se detiene): la posición está fuera
     * del tablero, la casilla ya fue revelada o está marcada, tiene mina,
     * o tiene al menos una mina vecina (se revela, pero no se expande).</p>
     *
     * <p><b>Caso recursivo</b>: la casilla tiene 0 minas vecinas; se revela y
     * se llama a la función para cada una de sus 8 vecinas.</p>
     *
     * <p>Tiempo O(n) y espacio O(n) en el peor caso (pila de llamadas),
     * siendo n el número de casillas.</p>
     */
    private void revelarRecursivo(int fila, int columna, ListaEnlazada<Casilla> reveladas) {
        if (!estaDentro(fila, columna)) {
            return;
        }
        Casilla casilla = casillas[fila][columna];
        if (!casilla.estaOculta() || casilla.tieneMina()) {
            return;
        }
        marcarRevelada(casilla, reveladas);
        if (casilla.getMinasAdyacentes() > 0) {
            return;
        }
        for (int k = 0; k < 8; k++) {
            revelarRecursivo(fila + DF[k], columna + DC[k], reveladas);
        }
    }

    /**
     * Expansión iterativa por anchura (BFS) usando una Cola de casillas pendientes.
     * Revela exactamente las mismas casillas que la versión recursiva, pero
     * "en ondas" desde el punto inicial y sin riesgo de desbordar la pila.
     */
    private void revelarConCola(int fila, int columna, ListaEnlazada<Casilla> reveladas) {
        Cola<Casilla> pendientes = new Cola<>();
        Casilla inicio = casillas[fila][columna];
        marcarRevelada(inicio, reveladas);
        pendientes.encolar(inicio);

        while (!pendientes.estaVacia()) {
            Casilla actual = pendientes.desencolar();
            if (actual.getMinasAdyacentes() > 0) {
                continue;
            }
            for (int k = 0; k < 8; k++) {
                int nf = actual.getFila() + DF[k];
                int nc = actual.getColumna() + DC[k];
                if (estaDentro(nf, nc)) {
                    Casilla vecina = casillas[nf][nc];
                    if (vecina.estaOculta() && !vecina.tieneMina()) {
                        marcarRevelada(vecina, reveladas);
                        pendientes.encolar(vecina);
                    }
                }
            }
        }
    }

    private void marcarRevelada(Casilla casilla, ListaEnlazada<Casilla> reveladas) {
        casilla.setEstado(Casilla.Estado.REVELADA);
        libresReveladas++;
        reveladas.agregarAlFinal(casilla);
    }

    /** Vuelve a ocultar las casillas indicadas (se usa al deshacer). */
    public void ocultar(ListaEnlazada<Casilla> lista) {
        for (Casilla casilla : lista) {
            if (casilla.estaRevelada()) {
                casilla.setEstado(Casilla.Estado.OCULTA);
                if (!casilla.tieneMina()) {
                    libresReveladas--;
                }
            }
        }
    }

    /**
     * Pone o quita una bandera.
     *
     * @return true si el estado cambió; false si la casilla ya estaba revelada
     */
    public boolean alternarMarca(int fila, int columna) {
        Casilla casilla = getCasilla(fila, columna);
        if (casilla.estaOculta()) {
            casilla.setEstado(Casilla.Estado.MARCADA);
            return true;
        }
        if (casilla.estaMarcada()) {
            casilla.setEstado(Casilla.Estado.OCULTA);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /** Se gana cuando todas las casillas sin mina están reveladas. */
    public boolean todasLibresReveladas() {
        return libresReveladas == filas * columnas - totalMinas;
    }

    public int contarMarcas() {
        int cuenta = 0;
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                if (casillas[f][c].estaMarcada()) {
                    cuenta++;
                }
            }
        }
        return cuenta;
    }

    public boolean estaDentro(int fila, int columna) {
        return fila >= 0 && fila < filas && columna >= 0 && columna < columnas;
    }

    /** @throws IndexOutOfBoundsException si la posición está fuera del tablero */
    public Casilla getCasilla(int fila, int columna) {
        validarPosicion(fila, columna);
        return casillas[fila][columna];
    }

    private void validarPosicion(int fila, int columna) {
        if (!estaDentro(fila, columna)) {
            throw new IndexOutOfBoundsException(
                    "Posición fuera del tablero: (" + fila + "," + columna + ")");
        }
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getTotalMinas() {
        return totalMinas;
    }

    public boolean isMinasColocadas() {
        return minasColocadas;
    }

    public int getLibresReveladas() {
        return libresReveladas;
    }
}
