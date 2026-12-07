package buscaminas.controlador;

import buscaminas.estructuras.ListaEnlazada;
import buscaminas.modelo.CriterioOrden;
import buscaminas.modelo.Dificultad;
import buscaminas.modelo.EstadoJuego;
import buscaminas.modelo.Juego;
import buscaminas.modelo.ModoExpansion;
import buscaminas.modelo.Ranking;
import buscaminas.modelo.RegistroPartida;
import buscaminas.persistencia.PersistenciaException;
import buscaminas.persistencia.RepositorioPartidas;
import buscaminas.vista.OyenteJuego;
import buscaminas.vista.ProveedorPuntajes;
import buscaminas.vista.VentanaPrincipal;

import javax.swing.Timer;

/**
 * Controlador (MVC): recibe las acciones de la vista, actualiza el modelo
 * ({@link Juego}) y le pide a la vista que se redibuje.
 */
public class ControladorJuego implements OyenteJuego, ProveedorPuntajes {

    private static final String NOMBRE_POR_DEFECTO = "Jugador";

    private final VentanaPrincipal vista;
    private final RepositorioPartidas repositorio;
    private final Timer temporizador;
    private Juego juego;
    private ModoExpansion modo = ModoExpansion.RECURSIVO;
    private String ultimoNombre = NOMBRE_POR_DEFECTO;

    public ControladorJuego(VentanaPrincipal vista, RepositorioPartidas repositorio) {
        this.vista = vista;
        this.repositorio = repositorio;
        this.temporizador = new Timer(1000, e -> {
            juego.avanzarSegundo();
            vista.actualizar(juego);
        });
    }

    /** Muestra la ventana con una partida fácil. */
    public void iniciar() {
        vista.setOyente(this);
        alNuevoJuego(Dificultad.FACIL);
        vista.setVisible(true);
        avisarLineasInvalidas();
    }

    // ------------------------------------------------------------------
    // Acciones del jugador
    // ------------------------------------------------------------------

    @Override
    public void alRevelar(int fila, int columna) {
        try {
            juego.revelar(fila, columna);
            despuesDeJugar();
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo revelar la casilla: " + e.getMessage());
        }
    }

    @Override
    public void alMarcar(int fila, int columna) {
        try {
            juego.alternarMarca(fila, columna);
            vista.actualizar(juego);
        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo marcar la casilla: " + e.getMessage());
        }
    }

    @Override
    public void alDeshacer() {
        if (juego.deshacer()) {
            if (juego.getEstado() == EstadoJuego.JUGANDO && !temporizador.isRunning()) {
                temporizador.start();
            }
            vista.actualizar(juego);
        }
    }

    @Override
    public void alNuevoJuego(Dificultad dificultad) {
        registrarDerrotaPendiente();
        temporizador.stop();
        juego = new Juego(dificultad, modo);
        vista.mostrarJuego(juego);
    }

    @Override
    public void alNuevoJuegoPersonalizado() {
        Dificultad dificultad = vista.pedirDificultadPersonalizada(juego.getDificultad());
        if (dificultad != null) {
            alNuevoJuego(dificultad);
        } else {
            vista.sincronizarMenu(juego); // restaura la selección del menú
        }
    }

    @Override
    public void alReiniciar() {
        alNuevoJuego(juego.getDificultad());
    }

    @Override
    public void alCambiarModo(ModoExpansion nuevoModo) {
        modo = nuevoModo;
        juego.setModo(nuevoModo);
        vista.actualizar(juego);
    }

    @Override
    public void alVerPuntajes() {
        vista.mostrarPuntajes(this);
    }

    @Override
    public void alSalir() {
        registrarDerrotaPendiente();
        temporizador.stop();
        vista.dispose();
        System.exit(0);
    }

    /** Arranca o detiene el reloj y procesa victoria/derrota. */
    private void despuesDeJugar() {
        EstadoJuego estado = juego.getEstado();
        if (estado == EstadoJuego.JUGANDO && !temporizador.isRunning()) {
            temporizador.start();
        } else if (juego.estaTerminado()) {
            temporizador.stop();
        }
        vista.actualizar(juego);

        if (estado == EstadoJuego.GANADO) {
            String nombre = vista.pedirNombreGanador(juego.getSegundos(), juego.calcularPuntaje(), ultimoNombre);
            if (nombre != null) {
                ultimoNombre = nombre;
                guardar(RegistroPartida.desdeJuego(juego, nombre));
            }
        }
    }

    /**
     * Una derrota se guarda recién cuando el jugador abandona la partida
     * (nuevo juego o salir), porque antes todavía puede deshacerla.
     */
    private void registrarDerrotaPendiente() {
        if (juego != null && juego.getEstado() == EstadoJuego.PERDIDO) {
            guardar(RegistroPartida.desdeJuego(juego, ultimoNombre));
        }
    }

    private void guardar(RegistroPartida registro) {
        try {
            repositorio.guardar(registro);
        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage() + "\nLa partida no quedó registrada.");
        }
    }

    private ListaEnlazada<RegistroPartida> cargarHistorial() {
        try {
            return repositorio.cargarTodas();
        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
            return new ListaEnlazada<>();
        }
    }

    private void avisarLineasInvalidas() {
        cargarHistorial();
        if (repositorio.getLineasInvalidas() > 0) {
            vista.mostrarAviso("Se ignoraron " + repositorio.getLineasInvalidas()
                    + " líneas dañadas en " + repositorio.getArchivo().getName() + ".");
        }
    }

    // ------------------------------------------------------------------
    // ProveedorPuntajes
    // ------------------------------------------------------------------

    @Override
    public RankingOrdenado obtenerRanking(String dificultad, CriterioOrden criterio) {
        ListaEnlazada<RegistroPartida> ganadas = Ranking.filtrarGanadas(cargarHistorial(), dificultad);
        long nanos = Ranking.ordenar(ganadas, criterio);
        return new RankingOrdenado(ganadas, nanos);
    }

    @Override
    public ListaEnlazada<RegistroPartida> obtenerHistorial() {
        return cargarHistorial();
    }

    @Override
    public void borrarHistorial() {
        try {
            repositorio.borrarTodo();
        } catch (PersistenciaException e) {
            vista.mostrarError(e.getMessage());
        }
    }
}
