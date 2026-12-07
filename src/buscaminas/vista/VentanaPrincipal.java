package buscaminas.vista;

import buscaminas.modelo.Dificultad;
import buscaminas.modelo.EstadoJuego;
import buscaminas.modelo.Juego;
import buscaminas.modelo.ModoExpansion;
import buscaminas.modelo.RegistroPartida;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Ventana principal del juego: menú, barra de información y tablero. */
public class VentanaPrincipal extends JFrame {

    private static final Color FONDO = new Color(38, 50, 56);
    private static final Color TEXTO = new Color(236, 239, 241);
    private static final Color ROJO = new Color(239, 83, 80);
    private static final Color VERDE = new Color(102, 187, 106);

    private final PanelTablero panelTablero = new PanelTablero();
    private final JLabel lblMinas = crearIndicador();
    private final JLabel lblTiempo = crearIndicador();
    private final JLabel lblMovimientos = crearIndicador();
    private final JLabel lblEstado = new JLabel(" ");
    private final JButton btnReiniciar = new JButton("Reiniciar (F2)");
    private final JButton btnDeshacer = new JButton("Deshacer (Ctrl+Z)");
    private final JMenuItem itemDeshacer = new JMenuItem("Deshacer");
    private final JRadioButtonMenuItem[] itemsDificultad = new JRadioButtonMenuItem[4];
    private final JRadioButtonMenuItem[] itemsModo = new JRadioButtonMenuItem[ModoExpansion.values().length];
    private OyenteJuego oyente;

    public VentanaPrincipal() {
        super("Buscaminas - Estructuras de Datos");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (oyente != null) {
                    oyente.alSalir();
                }
            }
        });
        setJMenuBar(crearMenu());

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(crearCabecera(), BorderLayout.NORTH);

        JPanel contenedorTablero = new JPanel(new GridBagLayout()); // centra el tablero
        contenedorTablero.setBackground(FONDO);
        contenedorTablero.add(panelTablero);
        JScrollPane scroll = new JScrollPane(contenedorTablero);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FONDO);
        raiz.add(scroll, BorderLayout.CENTER);

        lblEstado.setForeground(TEXTO);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(6, 12, 8, 12));
        lblEstado.setFont(lblEstado.getFont().deriveFont(Font.PLAIN, 13f));
        raiz.add(lblEstado, BorderLayout.SOUTH);

        setContentPane(raiz);
        setResizable(true);
    }

    // ------------------------------------------------------------------
    // Construcción de componentes
    // ------------------------------------------------------------------

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuJuego = new JMenu("Juego");
        JMenuItem itemNuevo = new JMenuItem("Nuevo juego");
        itemNuevo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0));
        itemNuevo.addActionListener(e -> notificar(() -> oyente.alReiniciar()));
        menuJuego.add(itemNuevo);

        int atajo = InputEvent.CTRL_DOWN_MASK;
        itemDeshacer.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, atajo));
        itemDeshacer.addActionListener(e -> notificar(() -> oyente.alDeshacer()));
        menuJuego.add(itemDeshacer);
        menuJuego.addSeparator();

        ButtonGroup grupoDificultad = new ButtonGroup();
        Dificultad[] niveles = Dificultad.predefinidas();
        for (int i = 0; i < niveles.length; i++) {
            Dificultad d = niveles[i];
            itemsDificultad[i] = new JRadioButtonMenuItem(d.toString());
            itemsDificultad[i].setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.ALT_DOWN_MASK));
            itemsDificultad[i].addActionListener(e -> notificar(() -> oyente.alNuevoJuego(d)));
            grupoDificultad.add(itemsDificultad[i]);
            menuJuego.add(itemsDificultad[i]);
        }
        itemsDificultad[3] = new JRadioButtonMenuItem("Personalizado...");
        itemsDificultad[3].addActionListener(e -> notificar(() -> oyente.alNuevoJuegoPersonalizado()));
        grupoDificultad.add(itemsDificultad[3]);
        menuJuego.add(itemsDificultad[3]);
        menuJuego.addSeparator();

        JMenuItem itemPuntajes = new JMenuItem("Ranking e historial");
        itemPuntajes.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, atajo));
        itemPuntajes.addActionListener(e -> notificar(() -> oyente.alVerPuntajes()));
        menuJuego.add(itemPuntajes);
        menuJuego.addSeparator();

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> notificar(() -> oyente.alSalir()));
        menuJuego.add(itemSalir);
        barra.add(menuJuego);

        JMenu menuOpciones = new JMenu("Opciones");
        JMenu menuModo = new JMenu("Algoritmo de expansión");
        ButtonGroup grupoModo = new ButtonGroup();
        ModoExpansion[] modos = ModoExpansion.values();
        for (int i = 0; i < modos.length; i++) {
            ModoExpansion m = modos[i];
            itemsModo[i] = new JRadioButtonMenuItem(m.getDescripcion());
            itemsModo[i].addActionListener(e -> notificar(() -> oyente.alCambiarModo(m)));
            grupoModo.add(itemsModo[i]);
            menuModo.add(itemsModo[i]);
        }
        menuOpciones.add(menuModo);
        barra.add(menuOpciones);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemComoJugar = new JMenuItem("Cómo jugar");
        itemComoJugar.addActionListener(e -> mostrarAyuda());
        menuAyuda.add(itemComoJugar);
        JMenuItem itemAcerca = new JMenuItem("Acerca de");
        itemAcerca.addActionListener(e -> mostrarAcercaDe());
        menuAyuda.add(itemAcerca);
        barra.add(menuAyuda);

        return barra;
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(FONDO);
        cabecera.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));

        JPanel indicadores = new JPanel(new GridLayout(1, 3, 10, 0));
        indicadores.setOpaque(false);
        indicadores.add(lblMinas);
        indicadores.add(lblTiempo);
        indicadores.add(lblMovimientos);
        cabecera.add(indicadores, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        botones.setOpaque(false);
        btnReiniciar.setFocusable(false);
        btnDeshacer.setFocusable(false);
        btnReiniciar.addActionListener(e -> notificar(() -> oyente.alReiniciar()));
        btnDeshacer.addActionListener(e -> notificar(() -> oyente.alDeshacer()));
        botones.add(btnReiniciar);
        botones.add(btnDeshacer);
        cabecera.add(botones, BorderLayout.SOUTH);
        return cabecera;
    }

    private static JLabel crearIndicador() {
        JLabel etiqueta = new JLabel("", JLabel.CENTER);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(new Color(55, 71, 79));
        etiqueta.setForeground(TEXTO);
        etiqueta.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        etiqueta.setPreferredSize(new Dimension(120, 32));
        return etiqueta;
    }

    private void notificar(Runnable accion) {
        if (oyente != null) {
            accion.run();
        }
    }

    // ------------------------------------------------------------------
    // Métodos que usa el controlador
    // ------------------------------------------------------------------

    public void setOyente(OyenteJuego oyente) {
        this.oyente = oyente;
        panelTablero.setOyente(oyente);
    }

    /** Muestra un juego nuevo y ajusta el tamaño de la ventana. */
    public void mostrarJuego(Juego juego) {
        panelTablero.setJuego(juego);
        sincronizarMenu(juego);
        actualizar(juego);
        pack();
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(getWidth(), pantalla.width - 40), Math.min(getHeight(), pantalla.height - 60));
        setLocationRelativeTo(null);
    }

    /** Refresca indicadores, botones, barra de estado y tablero. */
    public void actualizar(Juego juego) {
        lblMinas.setText("Minas: " + juego.getMinasRestantes());
        lblTiempo.setText("Tiempo: " + juego.getSegundos() + " s");
        lblMovimientos.setText("Jugadas: " + juego.getMovimientos());
        boolean puedeDeshacer = juego.puedeDeshacer();
        btnDeshacer.setEnabled(puedeDeshacer);
        itemDeshacer.setEnabled(puedeDeshacer);

        EstadoJuego estado = juego.getEstado();
        if (estado == EstadoJuego.PERDIDO) {
            lblEstado.setForeground(ROJO);
            lblEstado.setText("¡BOOM! Pisaste una mina. Ctrl+Z para deshacer (−"
                    + Juego.PENALIZACION_DESHACER + " pts) o F2 para empezar de nuevo.");
        } else if (estado == EstadoJuego.GANADO) {
            lblEstado.setForeground(VERDE);
            lblEstado.setText("¡Ganaste en " + juego.getSegundos() + " s! Puntaje: " + juego.calcularPuntaje());
        } else {
            lblEstado.setForeground(TEXTO);
            lblEstado.setText(juego.getDificultad() + "  |  Expansión: " + juego.getModo().getDescripcion()
                    + "  |  Clic izq.: revelar  ·  Clic der.: bandera");
        }
        panelTablero.repaint();
    }

    /** Marca en el menú la dificultad y el modo del juego actual. */
    public void sincronizarMenu(Juego juego) {
        seleccionarDificultad(juego.getDificultad());
        seleccionarModo(juego.getModo());
    }

    private void seleccionarDificultad(Dificultad dificultad) {
        Dificultad[] niveles = Dificultad.predefinidas();
        for (int i = 0; i < niveles.length; i++) {
            if (niveles[i] == dificultad) {
                itemsDificultad[i].setSelected(true);
                return;
            }
        }
        itemsDificultad[3].setSelected(true);
    }

    private void seleccionarModo(ModoExpansion modo) {
        itemsModo[modo.ordinal()].setSelected(true);
    }

    /**
     * Pide el nombre del ganador; repite la pregunta si el nombre no es válido.
     *
     * @return el nombre, o null si el jugador cancela
     */
    public String pedirNombreGanador(int segundos, int puntaje, String nombreSugerido) {
        String mensaje = "¡Felicidades, ganaste!\nTiempo: " + segundos + " s   Puntaje: " + puntaje
                + "\n\nEscribe tu nombre para el ranking:";
        while (true) {
            Object respuesta = JOptionPane.showInputDialog(this, mensaje, "¡Victoria!",
                    JOptionPane.PLAIN_MESSAGE, null, null, nombreSugerido);
            if (respuesta == null) {
                return null;
            }
            try {
                return RegistroPartida.limpiarNombre(respuesta.toString());
            } catch (IllegalArgumentException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    /**
     * Pide filas, columnas y minas; repite si los datos no son válidos.
     *
     * @return la dificultad creada, o null si el jugador cancela
     */
    public Dificultad pedirDificultadPersonalizada(Dificultad actual) {
        JSpinner filas = new JSpinner(new SpinnerNumberModel(actual.getFilas(),
                Dificultad.MIN_FILAS, Dificultad.MAX_FILAS, 1));
        JSpinner columnas = new JSpinner(new SpinnerNumberModel(actual.getColumnas(),
                Dificultad.MIN_COLUMNAS, Dificultad.MAX_COLUMNAS, 1));
        JSpinner minas = new JSpinner(new SpinnerNumberModel(actual.getMinas(), 1, 999, 1));
        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("Filas (" + Dificultad.MIN_FILAS + "-" + Dificultad.MAX_FILAS + "):"));
        panel.add(filas);
        panel.add(new JLabel("Columnas (" + Dificultad.MIN_COLUMNAS + "-" + Dificultad.MAX_COLUMNAS + "):"));
        panel.add(columnas);
        panel.add(new JLabel("Minas:"));
        panel.add(minas);

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(this, panel, "Tablero personalizado",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return Dificultad.personalizada((Integer) filas.getValue(),
                        (Integer) columnas.getValue(), (Integer) minas.getValue());
            } catch (IllegalArgumentException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    public void mostrarPuntajes(ProveedorPuntajes proveedor) {
        new DialogoPuntajes(this, proveedor).setVisible(true);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarAyuda() {
        JOptionPane.showMessageDialog(this,
                "OBJETIVO: descubrir todas las casillas que no tienen minas.\n\n"
                        + "• Clic izquierdo: revela una casilla. El primer clic nunca es una mina.\n"
                        + "• Clic derecho: pone o quita una bandera donde crees que hay una mina.\n"
                        + "• El número indica cuántas minas hay en las 8 casillas vecinas.\n"
                        + "• Si revelas una casilla sin minas cerca, se abren solas sus vecinas.\n"
                        + "• Ctrl+Z deshace la última jugada (incluso la que te hizo perder),\n"
                        + "  pero cada uso resta " + Juego.PENALIZACION_DESHACER + " puntos.\n\n"
                        + "PUNTAJE = minas × 100 − segundos × " + Juego.PENALIZACION_SEGUNDO
                        + " − deshacer × " + Juego.PENALIZACION_DESHACER + "\n\n"
                        + "Atajos: F2 nuevo juego · Alt+1/2/3 dificultad · Ctrl+R ranking",
                "Cómo jugar", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarAcercaDe() {
        JOptionPane.showMessageDialog(this,
                "Buscaminas\nProyecto final - SIS-211 Estructuras de Datos\n\n"
                        + "Estructuras: Matriz, Pila, Cola, Lista enlazada\n"
                        + "Ordenamiento: QuickSort y MergeSort\n"
                        + "Recursividad: expansión DFS, QuickSort, MergeSort",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }
}
