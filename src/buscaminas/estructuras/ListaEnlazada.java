package buscaminas.estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplemente enlazada genérica con referencia a la cabeza y al último nodo.
 *
 * <p>Uso en el juego: historial de partidas, ranking de puntajes y
 * registro de las casillas afectadas por cada movimiento.</p>
 *
 * <p>Complejidad:</p>
 * <ul>
 *   <li>agregarAlFinal / agregarAlInicio: O(1)</li>
 *   <li>obtener / eliminar por índice: O(n)</li>
 *   <li>recorrido completo con el iterador: O(n)</li>
 * </ul>
 *
 * @param <T> tipo de los elementos almacenados
 */
public class ListaEnlazada<T> implements Iterable<T> {

    /** Nodo interno de la lista. */
    private static class Nodo<T> {
        private T dato;
        private Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> cabeza;
    private Nodo<T> ultimo;
    private int tamano;

    /** Agrega un elemento al final. O(1) gracias a la referencia al último nodo. */
    public void agregarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        tamano++;
    }

    /** Agrega un elemento al inicio. O(1). */
    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        if (ultimo == null) {
            ultimo = nuevo;
        }
        tamano++;
    }

    /**
     * Devuelve el elemento en la posición indicada. O(n).
     *
     * @throws IndexOutOfBoundsException si el índice no es válido
     */
    public T obtener(int indice) {
        return nodoEn(indice).dato;
    }

    /**
     * Elimina y devuelve el elemento en la posición indicada. O(n).
     *
     * @throws IndexOutOfBoundsException si el índice no es válido
     */
    public T eliminar(int indice) {
        validarIndice(indice);
        Nodo<T> eliminado;
        if (indice == 0) {
            eliminado = cabeza;
            cabeza = cabeza.siguiente;
            if (cabeza == null) {
                ultimo = null;
            }
        } else {
            Nodo<T> anterior = nodoEn(indice - 1);
            eliminado = anterior.siguiente;
            anterior.siguiente = eliminado.siguiente;
            if (eliminado == ultimo) {
                ultimo = anterior;
            }
        }
        tamano--;
        return eliminado.dato;
    }

    /** Indica si la lista contiene el elemento (usa equals). O(n). */
    public boolean contiene(T dato) {
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            if (dato == null ? actual.dato == null : dato.equals(actual.dato)) {
                return true;
            }
        }
        return false;
    }

    /** Copia los elementos a un arreglo, en el mismo orden. O(n). */
    public Object[] aArreglo() {
        Object[] arreglo = new Object[tamano];
        int i = 0;
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            arreglo[i++] = actual.dato;
        }
        return arreglo;
    }

    /** Elimina todos los elementos. O(1). */
    public void vaciar() {
        cabeza = null;
        ultimo = null;
        tamano = 0;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }

    private Nodo<T> nodoEn(int indice) {
        validarIndice(indice);
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " fuera de rango (tamaño " + tamano + ")");
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cabeza;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            sb.append(actual.dato);
            if (actual.siguiente != null) {
                sb.append(", ");
            }
        }
        return sb.append(']').toString();
    }
}
