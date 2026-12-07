package buscaminas.modelo;

/**
 * Una celda del tablero. Cada casilla es un elemento de la matriz bidimensional
 * {@code Casilla[filas][columnas]} del {@link Tablero}.
 */
public class Casilla {

    /** Estados posibles de una casilla. */
    public enum Estado { OCULTA, REVELADA, MARCADA }

    private final int fila;
    private final int columna;
    private boolean mina;
    private int minasAdyacentes;
    private Estado estado = Estado.OCULTA;

    public Casilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public boolean tieneMina() {
        return mina;
    }

    void setMina(boolean mina) {
        this.mina = mina;
    }

    public int getMinasAdyacentes() {
        return minasAdyacentes;
    }

    void setMinasAdyacentes(int minasAdyacentes) {
        this.minasAdyacentes = minasAdyacentes;
    }

    public Estado getEstado() {
        return estado;
    }

    void setEstado(Estado estado) {
        this.estado = estado;
    }

    public boolean estaOculta() {
        return estado == Estado.OCULTA;
    }

    public boolean estaRevelada() {
        return estado == Estado.REVELADA;
    }

    public boolean estaMarcada() {
        return estado == Estado.MARCADA;
    }

    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
