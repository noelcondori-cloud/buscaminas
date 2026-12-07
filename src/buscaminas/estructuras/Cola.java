package buscaminas.estructuras;

/**
 * Cola (Queue) genérica implementada con nodos enlazados.
 * Política FIFO: el primer elemento en entrar es el primero en salir.
 *
 * <p>Uso en el juego: administra las casillas pendientes de descubrir
 * en la expansión iterativa por anchura (BFS).</p>
 *
 * <p>Complejidad: encolar, desencolar y verFrente son O(1).</p>
 *
 * @param <T> tipo de los elementos almacenados
 */
public class Cola<T> {

    /** Nodo interno de la cola. */
    private static class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;

    /** Inserta un elemento al final de la cola. O(1). */
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamano++;
    }

    /**
     * Retira y devuelve el elemento del frente. O(1).
     *
     * @throws IllegalStateException si la cola está vacía
     */
    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return dato;
    }

    /**
     * Devuelve el elemento del frente sin retirarlo. O(1).
     *
     * @throws IllegalStateException si la cola está vacía
     */
    public T verFrente() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        return frente.dato;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamano() {
        return tamano;
    }

    /** Elimina todos los elementos. O(1). */
    public void vaciar() {
        frente = null;
        fin = null;
        tamano = 0;
    }
}
