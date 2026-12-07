package buscaminas.vista;

import buscaminas.estructuras.ListaEnlazada;
import buscaminas.modelo.CriterioOrden;
import buscaminas.modelo.Dificultad;
import buscaminas.modelo.Ranking;
import buscaminas.modelo.RegistroPartida;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Locale;

/** Ventana con dos pestañas: ranking (partidas ganadas, ordenadas) e historial completo. */
public class DialogoPuntajes extends JDialog {

    private static final String[] COLUMNAS_RANKING =
            {"#", "Nombre", "Dificultad", "Tiempo (s)", "Jugadas", "Deshacer", "Puntaje", "Fecha"};
    private static final String[] COLUMNAS_HISTORIAL =
            {"Fecha", "Nombre", "Dificultad", "Resultado", "Tiempo (s)", "Jugadas", "Puntaje"};

    private final ProveedorPuntajes proveedor;
    private final JComboBox<String> comboDificultad = new JComboBox<>();
    private final JComboBox<CriterioOrden> comboCriterio = new JComboBox<>(CriterioOrden.values());
    private final JLabel lblAlgoritmo = new JLabel(" ");
    private final DefaultTableModel modeloRanking = crearModelo(COLUMNAS_RANKING);
    private final DefaultTableModel modeloHistorial = crearModelo(COLUMNAS_HISTORIAL);

    public DialogoPuntajes(JFrame padre, ProveedorPuntajes proveedor) {
        super(padre, "Ranking e historial", true);
        this.proveedor = proveedor;

        comboDificultad.addItem(Ranking.TODAS);
        for (Dificultad d : Dificultad.predefinidas()) {
            comboDificultad.addItem(d.getNombre());
        }
        comboDificultad.addItem(Dificultad.NOMBRE_PERSONALIZADO);
        comboDificultad.addActionListener(e -> cargarRanking());
        comboCriterio.addActionListener(e -> cargarRanking());

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Ranking (ganadas)", crearPanelRanking());
        pestanas.addTab("Historial de partidas", crearPanelHistorial());

        JButton btnBorrar = new JButton("Borrar historial");
        btnBorrar.addActionListener(e -> borrar());
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnBorrar);
        botones.add(btnCerrar);

        JPanel raiz = new JPanel(new BorderLayout(0, 6));
        raiz.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        raiz.add(pestanas, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
        setSize(new Dimension(820, 440));
        setLocationRelativeTo(padre);

        cargarRanking();
        cargarHistorial();
    }

    private JPanel crearPanelRanking() {
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Dificultad:"));
        filtros.add(comboDificultad);
        filtros.add(new JLabel("   Ordenar por:"));
        filtros.add(comboCriterio);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(filtros, BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla(modeloRanking, 35, 130, 80, 75, 65, 70, 70, 130)), BorderLayout.CENTER);
        lblAlgoritmo.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 0));
        panel.add(lblAlgoritmo, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(crearTabla(modeloHistorial, 130, 130, 80, 80, 75, 65, 70)), BorderLayout.CENTER);
        return panel;
    }

    private void cargarRanking() {
        CriterioOrden criterio = (CriterioOrden) comboCriterio.getSelectedItem();
        String dificultad = (String) comboDificultad.getSelectedItem();
        ProveedorPuntajes.RankingOrdenado ranking = proveedor.obtenerRanking(dificultad, criterio);

        modeloRanking.setRowCount(0);
        int posicion = 1;
        for (RegistroPartida r : ranking.getRegistros()) {
            modeloRanking.addRow(new Object[]{posicion++, r.getNombre(), r.getDificultad(),
                    r.getSegundos(), r.getMovimientos(), r.getDeshaceres(), r.getPuntaje(), r.getFecha()});
        }
        lblAlgoritmo.setText(String.format(Locale.ROOT,
                "Ordenado con %s en %.3f ms  (%d partidas)", criterio.getAlgoritmo(),
                ranking.getNanosegundos() / 1_000_000.0, ranking.getRegistros().tamano()));
    }

    private void cargarHistorial() {
        ListaEnlazada<RegistroPartida> historial = proveedor.obtenerHistorial();
        modeloHistorial.setRowCount(0);
        for (RegistroPartida r : historial) {
            modeloHistorial.insertRow(0, new Object[]{r.getFecha(), r.getNombre(), r.getDificultad(),
                    r.esGanada() ? "Ganada" : "Perdida", r.getSegundos(), r.getMovimientos(), r.getPuntaje()});
        }
    }

    private void borrar() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres borrar todo el historial y el ranking?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion == JOptionPane.YES_OPTION) {
            proveedor.borrarHistorial();
            cargarRanking();
            cargarHistorial();
        }
    }

    private static DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static JTable crearTabla(DefaultTableModel modelo, int... anchos) {
        JTable tabla = new JTable(modelo);
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.setRowHeight(22);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
        return tabla;
    }
}
