package buscaminas.modelo;

/**
 * Configuración del tablero: tamaño y cantidad de minas.
 * Ofrece tres niveles predefinidos y uno personalizado validado.
 */
public final class Dificultad {

    public static final int MIN_FILAS = 5;
    public static final int MAX_FILAS = 24;
    public static final int MIN_COLUMNAS = 5;
    public static final int MAX_COLUMNAS = 40;
    /** Casillas libres garantizadas alrededor del primer clic (zona 3x3). */
    public static final int ZONA_SEGURA = 9;

    public static final Dificultad FACIL = new Dificultad("Fácil", 9, 9, 10);
    public static final Dificultad MEDIO = new Dificultad("Medio", 16, 16, 40);
    public static final Dificultad DIFICIL = new Dificultad("Difícil", 16, 30, 99);
    public static final String NOMBRE_PERSONALIZADO = "Personalizado";

    private final String nombre;
    private final int filas;
    private final int columnas;
    private final int minas;

    private Dificultad(String nombre, int filas, int columnas, int minas) {
        validar(filas, columnas, minas);
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
        this.minas = minas;
    }

    /**
     * Crea una dificultad personalizada.
     *
     * @throws IllegalArgumentException si los valores están fuera de rango
     */
    public static Dificultad personalizada(int filas, int columnas, int minas) {
        return new Dificultad(NOMBRE_PERSONALIZADO, filas, columnas, minas);
    }

    /** Niveles predefinidos, en orden. */
    public static Dificultad[] predefinidas() {
        return new Dificultad[]{FACIL, MEDIO, DIFICIL};
    }

    private static void validar(int filas, int columnas, int minas) {
        if (filas < MIN_FILAS || filas > MAX_FILAS) {
            throw new IllegalArgumentException(
                    "Las filas deben estar entre " + MIN_FILAS + " y " + MAX_FILAS + ".");
        }
        if (columnas < MIN_COLUMNAS || columnas > MAX_COLUMNAS) {
            throw new IllegalArgumentException(
                    "Las columnas deben estar entre " + MIN_COLUMNAS + " y " + MAX_COLUMNAS + ".");
        }
        int maximoMinas = filas * columnas - ZONA_SEGURA;
        if (minas < 1 || minas > maximoMinas) {
            throw new IllegalArgumentException(
                    "Para un tablero de " + filas + "x" + columnas
                            + " las minas deben estar entre 1 y " + maximoMinas + ".");
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getMinas() {
        return minas;
    }

    @Override
    public String toString() {
        return nombre + " (" + filas + "x" + columnas + ", " + minas + " minas)";
    }
}
