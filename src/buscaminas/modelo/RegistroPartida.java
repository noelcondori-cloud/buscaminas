package buscaminas.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

/**
 * Resultado de una partida terminada. Se guarda en el historial
 * (lista enlazada) y en el archivo de texto.
 */
public class RegistroPartida {

    /** Resultado posible de una partida. */
    public enum Resultado { GANADA, PERDIDA }

    public static final int MAX_LONGITUD_NOMBRE = 20;
    private static final String SEPARADOR = ";";
    private static final int CAMPOS = 8;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Criterios de comparación usados por los algoritmos de ordenamiento.
    public static final Comparator<RegistroPartida> POR_TIEMPO = (a, b) -> {
        int porTiempo = Integer.compare(a.segundos, b.segundos);
        return porTiempo != 0 ? porTiempo : Integer.compare(b.puntaje, a.puntaje);
    };
    public static final Comparator<RegistroPartida> POR_PUNTAJE =
            (a, b) -> Integer.compare(b.puntaje, a.puntaje);
    public static final Comparator<RegistroPartida> POR_NOMBRE =
            (a, b) -> a.nombre.compareToIgnoreCase(b.nombre);
    public static final Comparator<RegistroPartida> POR_FECHA =
            (a, b) -> b.fecha.compareTo(a.fecha);

    private final String nombre;
    private final String dificultad;
    private final Resultado resultado;
    private final int segundos;
    private final int movimientos;
    private final int deshaceres;
    private final int puntaje;
    private final String fecha;

    /**
     * @throws IllegalArgumentException si el nombre está vacío o algún valor es negativo
     */
    public RegistroPartida(String nombre, String dificultad, Resultado resultado, int segundos,
                           int movimientos, int deshaceres, int puntaje, String fecha) {
        this.nombre = limpiarNombre(nombre);
        if (dificultad == null || dificultad.trim().isEmpty()) {
            throw new IllegalArgumentException("La dificultad es obligatoria");
        }
        if (resultado == null) {
            throw new IllegalArgumentException("El resultado es obligatorio");
        }
        if (segundos < 0 || movimientos < 0 || deshaceres < 0 || puntaje < 0) {
            throw new IllegalArgumentException("Los valores numéricos no pueden ser negativos");
        }
        this.dificultad = dificultad.replace(SEPARADOR, ",").trim();
        this.resultado = resultado;
        this.segundos = segundos;
        this.movimientos = movimientos;
        this.deshaceres = deshaceres;
        this.puntaje = puntaje;
        this.fecha = fecha == null ? LocalDateTime.now().format(FORMATO_FECHA) : fecha.trim();
    }

    /** Crea el registro a partir de una partida terminada. */
    public static RegistroPartida desdeJuego(Juego juego, String nombre) {
        if (!juego.estaTerminado()) {
            throw new IllegalStateException("La partida todavía no terminó");
        }
        Resultado resultado = juego.getEstado() == EstadoJuego.GANADO
                ? Resultado.GANADA : Resultado.PERDIDA;
        return new RegistroPartida(nombre, juego.getDificultad().getNombre(), resultado,
                juego.getSegundos(), juego.getMovimientos(), juego.getDeshaceres(),
                juego.calcularPuntaje(), null);
    }

    /**
     * Valida y normaliza un nombre de jugador.
     *
     * @throws IllegalArgumentException si está vacío o es demasiado largo
     */
    public static String limpiarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        String limpio = nombre.replace(SEPARADOR, ",").replace('\n', ' ').replace('\r', ' ').trim();
        if (limpio.length() > MAX_LONGITUD_NOMBRE) {
            throw new IllegalArgumentException(
                    "El nombre no puede tener más de " + MAX_LONGITUD_NOMBRE + " caracteres");
        }
        return limpio;
    }

    /** Convierte el registro a una línea de texto separada por ';'. */
    public String aLinea() {
        return String.join(SEPARADOR, nombre, dificultad, resultado.name(),
                String.valueOf(segundos), String.valueOf(movimientos),
                String.valueOf(deshaceres), String.valueOf(puntaje), fecha);
    }

    /**
     * Reconstruye un registro desde una línea del archivo.
     *
     * @throws IllegalArgumentException si la línea está mal formada
     */
    public static RegistroPartida desdeLinea(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException("Línea nula");
        }
        String[] partes = linea.split(SEPARADOR, -1);
        if (partes.length != CAMPOS) {
            throw new IllegalArgumentException("Se esperaban " + CAMPOS + " campos: " + linea);
        }
        try {
            return new RegistroPartida(partes[0], partes[1], Resultado.valueOf(partes[2].trim()),
                    Integer.parseInt(partes[3].trim()), Integer.parseInt(partes[4].trim()),
                    Integer.parseInt(partes[5].trim()), Integer.parseInt(partes[6].trim()),
                    partes[7]);
        } catch (IllegalArgumentException e) { // incluye NumberFormatException
            throw new IllegalArgumentException("Línea mal formada: " + linea, e);
        }
    }

    public String getNombre() {
        return nombre;
    }

    public String getDificultad() {
        return dificultad;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public boolean esGanada() {
        return resultado == Resultado.GANADA;
    }

    public int getSegundos() {
        return segundos;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getDeshaceres() {
        return deshaceres;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return nombre + " - " + dificultad + " - " + resultado + " - " + segundos + "s - " + puntaje + " pts";
    }
}
