package buscaminas.modelo;

import buscaminas.algoritmos.MergeSort;
import buscaminas.algoritmos.QuickSort;
import buscaminas.estructuras.ListaEnlazada;

/** Operaciones sobre el historial: filtrar partidas ganadas y ordenarlas. */
public final class Ranking {

    /** Valor del filtro que incluye todas las dificultades. */
    public static final String TODAS = "Todas";

    private Ranking() {
    }

    /**
     * Devuelve una nueva lista solo con las partidas ganadas de la dificultad
     * indicada ({@link #TODAS} para no filtrar). O(n).
     */
    public static ListaEnlazada<RegistroPartida> filtrarGanadas(
            ListaEnlazada<RegistroPartida> historial, String dificultad) {
        ListaEnlazada<RegistroPartida> resultado = new ListaEnlazada<>();
        for (RegistroPartida registro : historial) {
            boolean coincide = dificultad == null || TODAS.equals(dificultad)
                    || registro.getDificultad().equals(dificultad);
            if (registro.esGanada() && coincide) {
                resultado.agregarAlFinal(registro);
            }
        }
        return resultado;
    }

    /**
     * Ordena la lista con el algoritmo del criterio.
     *
     * @return tiempo empleado en nanosegundos
     */
    public static long ordenar(ListaEnlazada<RegistroPartida> lista, CriterioOrden criterio) {
        long inicio = System.nanoTime();
        if (criterio.getAlgoritmo() == CriterioOrden.Algoritmo.QUICKSORT) {
            QuickSort.ordenar(lista, criterio.getComparador());
        } else {
            MergeSort.ordenar(lista, criterio.getComparador());
        }
        return System.nanoTime() - inicio;
    }
}
