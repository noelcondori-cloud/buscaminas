package buscaminas.vista;

import buscaminas.modelo.Dificultad;
import buscaminas.modelo.ModoExpansion;

/**
 * Acciones del usuario que la vista notifica al controlador.
 * Así la vista no depende de la clase concreta del controlador (MVC).
 */
public interface OyenteJuego {

    void alRevelar(int fila, int columna);

    void alMarcar(int fila, int columna);

    void alNuevoJuego(Dificultad dificultad);

    void alNuevoJuegoPersonalizado();

    void alReiniciar();

    void alDeshacer();

    void alCambiarModo(ModoExpansion modo);

    void alVerPuntajes();

    void alSalir();
}
