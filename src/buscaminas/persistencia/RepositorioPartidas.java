package buscaminas.persistencia;

import buscaminas.estructuras.ListaEnlazada;
import buscaminas.modelo.RegistroPartida;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Guarda y carga el historial de partidas en un archivo de texto (una partida por línea).
 * Las líneas dañadas se ignoran y se cuentan, sin detener el programa.
 */
public class RepositorioPartidas {

    private final File archivo;
    private int lineasInvalidas;

    public RepositorioPartidas(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo es obligatoria");
        }
        this.archivo = new File(ruta);
    }

    /** Carga todas las partidas en el orden en que se jugaron. */
    public ListaEnlazada<RegistroPartida> cargarTodas() throws PersistenciaException {
        ListaEnlazada<RegistroPartida> partidas = new ListaEnlazada<>();
        lineasInvalidas = 0;
        if (!archivo.exists()) {
            return partidas;
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                try {
                    partidas.agregarAlFinal(RegistroPartida.desdeLinea(linea));
                } catch (IllegalArgumentException e) {
                    lineasInvalidas++;
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + archivo.getName(), e);
        }
        return partidas;
    }

    /** Agrega una partida al final del archivo. */
    public void guardar(RegistroPartida registro) throws PersistenciaException {
        if (registro == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo");
        }
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new PersistenciaException("No se pudo crear la carpeta " + carpeta, null);
        }
        try (BufferedWriter escritor = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(archivo, true), StandardCharsets.UTF_8))) {
            escritor.write(registro.aLinea());
            escritor.newLine();
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar en " + archivo.getName(), e);
        }
    }

    /** Elimina el archivo de partidas. */
    public void borrarTodo() throws PersistenciaException {
        if (archivo.exists() && !archivo.delete()) {
            throw new PersistenciaException("No se pudo borrar " + archivo.getName(), null);
        }
    }

    /** Cantidad de líneas dañadas encontradas en la última carga. */
    public int getLineasInvalidas() {
        return lineasInvalidas;
    }

    public File getArchivo() {
        return archivo;
    }
}
