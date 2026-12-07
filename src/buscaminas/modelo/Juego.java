package buscaminas.modelo;

import buscaminas.estructuras.ListaEnlazada;
import buscaminas.estructuras.Pila;

import java.util.Random;

/**
 * Lógica de una partida: reglas, estado, contador de tiempo, movimientos
 * y la Pila de deshacer.
 */
public class Juego {

    /** Puntos que se restan por cada segundo transcurrido. */
    public static final int PENALIZACION_SEGUNDO = 5;
    /** Puntos que se restan por cada vez que se usa deshacer. */
    public static final int PENALIZACION_DESHACER = 100;
    /** Puntaje mínimo de una partida ganada. */
    public static final int PUNTAJE_MINIMO = 10;

    private final Dificultad dificultad;
    private final Tablero tablero;
    private final Pila<Movimiento> pilaDeshacer = new Pila<>();
    private ModoExpansion modo;
    private EstadoJuego estado = EstadoJuego.LISTO;
    private Casilla minaExplotada;
    private int movimientos;
    private int deshaceres;
    private int segundos;

    public Juego(Dificultad dificultad, ModoExpansion modo) {
        this(dificultad, modo, new Random());
    }

    public Juego(Dificultad dificultad, ModoExpansion modo, Random aleatorio) {
        if (dificultad == null || modo == null) {
            throw new IllegalArgumentException("La dificultad y el modo son obligatorios");
        }
        this.dificultad = dificultad;
        this.modo = modo;
        this.tablero = new Tablero(dificultad.getFilas(), dificultad.getColumnas(),
                dificultad.getMinas(), aleatorio);
    }

    /**
     * Revela una casilla y actualiza el estado de la partida.
     *
     * @return casillas reveladas por esta jugada (vacía si no hubo cambios)
     */
    public ListaEnlazada<Casilla> revelar(int fila, int columna) {
        if (estaTerminado()) {
            return new ListaEnlazada<>();
        }
        ListaEnlazada<Casilla> afectadas = tablero.revelar(fila, columna, modo);
        if (afectadas.estaVacia()) {
            return afectadas;
        }
        estado = EstadoJuego.JUGANDO;
        movimientos++;
        pilaDeshacer.apilar(new Movimiento(Movimiento.Tipo.REVELAR, fila, columna, afectadas));

        Casilla casilla = tablero.getCasilla(fila, columna);
        if (casilla.tieneMina()) {
            estado = EstadoJuego.PERDIDO;
            minaExplotada = casilla;
        } else if (tablero.todasLibresReveladas()) {
            estado = EstadoJuego.GANADO;
        }
        return afectadas;
    }

    /**
     * Pone o quita una bandera.
     *
     * @return true si la marca cambió
     */
    public boolean alternarMarca(int fila, int columna) {
        if (estaTerminado()) {
            return false;
        }
        if (!tablero.alternarMarca(fila, columna)) {
            return false;
        }
        movimientos++;
        ListaEnlazada<Casilla> afectada = new ListaEnlazada<>();
        afectada.agregarAlFinal(tablero.getCasilla(fila, columna));
        pilaDeshacer.apilar(new Movimiento(Movimiento.Tipo.MARCAR, fila, columna, afectada));
        return true;
    }

    /**
     * Deshace el último movimiento usando la pila (LIFO). También permite
     * deshacer la jugada que hizo perder, con penalización en el puntaje.
     *
     * @return true si se deshizo algo
     */
    public boolean deshacer() {
        if (estado == EstadoJuego.GANADO || pilaDeshacer.estaVacia()) {
            return false;
        }
        Movimiento ultimo = pilaDeshacer.desapilar();
        if (ultimo.getTipo() == Movimiento.Tipo.REVELAR) {
            tablero.ocultar(ultimo.getCasillasAfectadas());
            if (estado == EstadoJuego.PERDIDO) {
                estado = EstadoJuego.JUGANDO;
                minaExplotada = null;
            }
        } else {
            tablero.alternarMarca(ultimo.getFila(), ultimo.getColumna());
        }
        deshaceres++;
        return true;
    }

    /** Llamado cada segundo por el temporizador de la interfaz. */
    public void avanzarSegundo() {
        if (estado == EstadoJuego.JUGANDO) {
            segundos++;
        }
    }

    /**
     * Puntaje de la partida ganada:
     * minas·100 − segundos·5 − deshacer·100 (mínimo 10). Si no se ganó, 0.
     */
    public int calcularPuntaje() {
        if (estado != EstadoJuego.GANADO) {
            return 0;
        }
        int base = dificultad.getMinas() * 100;
        int puntaje = base - segundos * PENALIZACION_SEGUNDO - deshaceres * PENALIZACION_DESHACER;
        return Math.max(PUNTAJE_MINIMO, puntaje);
    }

    public boolean estaTerminado() {
        return estado == EstadoJuego.GANADO || estado == EstadoJuego.PERDIDO;
    }

    public boolean puedeDeshacer() {
        return estado != EstadoJuego.GANADO && !pilaDeshacer.estaVacia();
    }

    public int getMinasRestantes() {
        return dificultad.getMinas() - tablero.contarMarcas();
    }

    public void setModo(ModoExpansion modo) {
        if (modo == null) {
            throw new IllegalArgumentException("El modo no puede ser nulo");
        }
        this.modo = modo;
    }

    public ModoExpansion getModo() {
        return modo;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public Casilla getMinaExplotada() {
        return minaExplotada;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getDeshaceres() {
        return deshaceres;
    }

    public int getSegundos() {
        return segundos;
    }
}
