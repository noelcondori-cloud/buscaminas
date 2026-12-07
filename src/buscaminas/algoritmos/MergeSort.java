package buscaminas.algoritmos;

import buscaminas.estructuras.ListaEnlazada;

import java.util.Comparator;

/**
 * Ordenamiento por mezcla (MergeSort) recursivo, genérico.
 *
 * <p>Divide el arreglo en dos mitades, ordena cada mitad recursivamente
 * y luego las mezcla en orden.</p>
 *
 * <ul>
 *   <li>Tiempo: O(n log n) en todos los casos.</li>
 *   <li>Espacio: O(n) por el arreglo auxiliar.</li>
 *   <li>Es estable: los elementos iguales conservan su orden original.</li>
 * </ul>
 */
public final class MergeSort {

    private MergeSort() {
    }

    /** Ordena el arreglo completo según el comparador. */
    @SuppressWarnings("unchecked")
    public static <T> void ordenar(T[] arreglo, Comparator<? super T> comparador) {
        if (arreglo == null || comparador == null) {
            throw new IllegalArgumentException("El arreglo y el comparador no pueden ser nulos");
        }
        T[] auxiliar = (T[]) new Object[arreglo.length];
        mergeSort(arreglo, auxiliar, 0, arreglo.length - 1, comparador);
    }

    /** Ordena una lista enlazada copiándola a un arreglo y reconstruyéndola. */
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

    private static <T> void mergeSort(T[] a, T[] aux, int izquierda, int derecha, Comparator<? super T> cmp) {
        // Caso base: 0 o 1 elementos.
        if (izquierda >= derecha) {
            return;
        }
        // Caso recursivo: dividir, ordenar cada mitad y mezclar.
        int medio = izquierda + (derecha - izquierda) / 2;
        mergeSort(a, aux, izquierda, medio, cmp);
        mergeSort(a, aux, medio + 1, derecha, cmp);
        mezclar(a, aux, izquierda, medio, derecha, cmp);
    }

    private static <T> void mezclar(T[] a, T[] aux, int izquierda, int medio, int derecha, Comparator<? super T> cmp) {
        for (int k = izquierda; k <= derecha; k++) {
            aux[k] = a[k];
        }
        int i = izquierda;
        int j = medio + 1;
        for (int k = izquierda; k <= derecha; k++) {
            if (i > medio) {
                a[k] = aux[j++];
            } else if (j > derecha) {
                a[k] = aux[i++];
            } else if (cmp.compare(aux[j], aux[i]) < 0) {
                a[k] = aux[j++];
            } else {
                a[k] = aux[i++]; // "<=" a la izquierda: garantiza estabilidad
            }
        }
    }
}
