package buscaminas.modelo;

/** Estados por los que pasa una partida. */
public enum EstadoJuego {
    /** Tablero nuevo; las minas se colocan tras el primer clic. */
    LISTO,
    JUGANDO,
    GANADO,
    PERDIDO
}
