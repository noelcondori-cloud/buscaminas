package buscaminas.algoritmos;

import buscaminas.estructuras.ListaEnlazada;

import java.util.Comparator;

/**
 * Ordenamiento rápido (QuickSort) recursivo, genérico.
 *
 * <p>Estrategia "divide y vencerás": se elige un pivote (el elemento central),
 * se particiona el arreglo dejando a la izquierda los menores o iguales y a la
 * derecha los mayores, y se ordena recursivamente cada mitad.</p>
 *
 * <ul>
 *   <li>Tiempo: O(n log n) promedio, O(n²) en el peor caso.</li>
 *   <li>Espacio: O(log n) promedio por la pila de recursión (ordena en el mismo arreglo).</li>
 *   <li>No es estable.</li>
 * </ul>
 */
public final class QuickSort {

    private QuickSort() {
    }

    /** Ordena el arreglo completo según el comparador. */
    public static <T> void ordenar(T[] arreglo, Comparator<? super T> comparador) {
        if (arreglo == null || comparador == null) {
            throw new IllegalArgumentException("El arreglo y el comparador no pueden ser nulos");
        }
        quickSort(arreglo, 0, arreglo.length - 1, comparador);
    }

    /**
     * Ordena una lista enlazada: la copia a un arreglo (O(n)), la ordena
     * y la reconstruye (O(n)).
     */
    @SuppressWarnings("unchecked")
    public static <T> void ordenar(ListaEnlazada<T> lista, Comparator<? super T> comparador) {
        if (lista == null) {
            throw new IllegalArgumentException("La lista no puede ser nula");
        }
        T[] arreglo = (T[]) lista.aArreglo();
        ordenar(arreglo, comparador);
        lista.vaciar();
        for (T elemento : arreglo) {
            lista.agregarAlFinal(elemento);
        }
    }

    private static <T> void quickSort(T[] a, int izquierda, int derecha, Comparator<? super T> cmp) {
        // Caso base: un subarreglo de 0 o 1 elementos ya está ordenado.
        if (izquierda >= derecha) {
            return;
        }
        // Caso recursivo: particionar y ordenar cada lado.
        int posicionPivote = particionar(a, izquierda, derecha, cmp);
        quickSort(a, izquierda, posicionPivote - 1, cmp);
        quickSort(a, posicionPivote + 1, derecha, cmp);
    }

    /** Partición de Lomuto usando como pivote el elemento central. */
    private static <T> int particionar(T[] a, int izquierda, int derecha, Comparator<? super T> cmp) {
        int medio = izquierda + (derecha - izquierda) / 2;
        intercambiar(a, medio, derecha);
        T pivote = a[derecha];
        int i = izquierda - 1;
        for (int j = izquierda; j < derecha; j++) {
            if (cmp.compare(a[j], pivote) <= 0) {
                i++;
                intercambiar(a, i, j);
            }
        }
        intercambiar(a, i + 1, derecha);
        return i + 1;
    }

    private static <T> void intercambiar(T[] a, int i, int j) {
        T temporal = a[i];
        a[i] = a[j];
        a[j] = temporal;
    }
}
