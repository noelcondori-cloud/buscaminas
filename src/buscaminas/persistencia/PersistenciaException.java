package buscaminas.persistencia;

/** Error al leer o escribir el archivo de partidas. */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
