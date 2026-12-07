package buscaminas.estructuras;

/**
 * Pila (Stack) genérica implementada con nodos enlazados.
 * Política LIFO: el último elemento en entrar es el primero en salir.
 *
 * <p>Uso en el juego: guarda los movimientos realizados para poder
 * deshacerlos en orden inverso (Ctrl+Z).</p>
 *
 * <p>Complejidad: apilar, desapilar y verCima son O(1).</p>
 *
 * @param <T> tipo de los elementos almacenados
 */
public class Pila<T> {

    /** Nodo interno de la pila. */
    private static class Nodo<T> {
        private final T dato;
        private final Nodo<T> siguiente;

        Nodo(T dato, Nodo<T> siguiente) {
            this.dato = dato;
            this.siguiente = siguiente;
        }
    }

    private Nodo<T> cima;
    private int tamano;

    /** Inserta un elemento en la cima. O(1). */
    public void apilar(T dato) {
        cima = new Nodo<>(dato, cima);
        tamano++;
    }

    /**
     * Retira y devuelve el elemento de la cima. O(1).
     *
     * @throws IllegalStateException si la pila está vacía
     */
    public T desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        T dato = cima.dato;
        cima = cima.siguiente;
        tamano--;
        return dato;
    }

    /**
     * Devuelve el elemento de la cima sin retirarlo. O(1).
     *
     * @throws IllegalStateException si la pila está vacía
     */
    public T verCima() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        return cima.dato;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int tamano() {
        return tamano;
    }

    /** Elimina todos los elementos. O(1). */
    public void vaciar() {
        cima = null;
        tamano = 0;
    }
}
