package buscaminas;

import buscaminas.controlador.ControladorJuego;
import buscaminas.persistencia.RepositorioPartidas;
import buscaminas.vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada del programa. */
public final class Main {

    /** Archivo donde se guardan el historial y el ranking. */
    public static final String ARCHIVO_PARTIDAS = "partidas.txt";

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si falla, Swing usa su apariencia por defecto.
            }
            new ControladorJuego(new VentanaPrincipal(), new RepositorioPartidas(ARCHIVO_PARTIDAS)).iniciar();
        });
    }
}
