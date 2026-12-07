package buscaminas.modelo;

import java.util.Comparator;

/**
 * Criterios para ordenar el ranking. Cada criterio indica qué comparador
 * y qué algoritmo de ordenamiento se utiliza.
 */
public enum CriterioOrden {
    TIEMPO("Mejor tiempo", RegistroPartida.POR_TIEMPO, Algoritmo.QUICKSORT),
    PUNTAJE("Mayor puntaje", RegistroPartida.POR_PUNTAJE, Algoritmo.MERGESORT),
    NOMBRE("Nombre (A-Z)", RegistroPartida.POR_NOMBRE, Algoritmo.QUICKSORT),
    FECHA("Más recientes", RegistroPartida.POR_FECHA, Algoritmo.MERGESORT);

    /** Algoritmos de ordenamiento disponibles. */
    public enum Algoritmo {
        QUICKSORT("QuickSort"),
        MERGESORT("MergeSort");

        private final String nombre;

        Algoritmo(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    private final String descripcion;
    private final Comparator<RegistroPartida> comparador;
    private final Algoritmo algoritmo;

    CriterioOrden(String descripcion, Comparator<RegistroPartida> comparador, Algoritmo algoritmo) {
        this.descripcion = descripcion;
        this.comparador = comparador;
        this.algoritmo = algoritmo;
    }

    public Comparator<RegistroPartida> getComparador() {
        return comparador;
    }

    public Algoritmo getAlgoritmo() {
        return algoritmo;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
