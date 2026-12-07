package buscaminas.vista;

import buscaminas.estructuras.ListaEnlazada;
import buscaminas.modelo.CriterioOrden;
import buscaminas.modelo.RegistroPartida;

/** Datos que necesita la ventana de puntajes; lo implementa el controlador. */
public interface ProveedorPuntajes {

    /** Resultado de ordenar el ranking, con el tiempo que tomó. */
    final class RankingOrdenado {
        private final ListaEnlazada<RegistroPartida> registros;
        private final long nanosegundos;

        public RankingOrdenado(ListaEnlazada<RegistroPartida> registros, long nanosegundos) {
            this.registros = registros;
            this.nanosegundos = nanosegundos;
        }

        public ListaEnlazada<RegistroPartida> getRegistros() {
            return registros;
        }

        public long getNanosegundos() {
            return nanosegundos;
        }
    }

    RankingOrdenado obtenerRanking(String dificultad, CriterioOrden criterio);

    ListaEnlazada<RegistroPartida> obtenerHistorial();

    void borrarHistorial();
}
