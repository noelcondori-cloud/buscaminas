package buscaminas.modelo;

import buscaminas.estructuras.ListaEnlazada;

/**
 * Una jugada realizada. Se guarda en la Pila de deshacer junto con la
 * lista de casillas que modificó, para poder revertirla exactamente.
 */
public class Movimiento {

    /** Tipos de jugada. */
    public enum Tipo { REVELAR, MARCAR }

    private final Tipo tipo;
    private final int fila;
    private final int columna;
    private final ListaEnlazada<Casilla> casillasAfectadas;

    public Movimiento(Tipo tipo, int fila, int columna, ListaEnlazada<Casilla> casillasAfectadas) {
        this.tipo = tipo;
        this.fila = fila;
        this.columna = columna;
        this.casillasAfectadas = casillasAfectadas;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public ListaEnlazada<Casilla> getCasillasAfectadas() {
        return casillasAfectadas;
    }
}
