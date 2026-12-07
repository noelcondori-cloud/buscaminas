package buscaminas.vista;

import buscaminas.modelo.Casilla;
import buscaminas.modelo.EstadoJuego;
import buscaminas.modelo.Juego;
import buscaminas.modelo.Tablero;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Dibuja el tablero (la matriz de casillas) y traduce los clics del ratón
 * a coordenadas fila/columna.
 */
public class PanelTablero extends JPanel {

    public static final int TAM_CASILLA = 30;
    private static final int MARGEN = 8;

    private static final Color FONDO = new Color(38, 50, 56);
    private static final Color OCULTA = new Color(96, 125, 139);
    private static final Color OCULTA_HOVER = new Color(128, 156, 170);
    private static final Color OCULTA_BRILLO = new Color(144, 164, 174);
    private static final Color REVELADA = new Color(236, 239, 241);
    private static final Color EXPLOTADA = new Color(229, 57, 53);
    private static final Color[] COLOR_NUMERO = {
            null,
            new Color(25, 118, 210),   // 1 azul
            new Color(56, 142, 60),    // 2 verde
            new Color(211, 47, 47),    // 3 rojo
            new Color(48, 63, 159),    // 4 azul oscuro
            new Color(141, 30, 30),    // 5 granate
            new Color(0, 131, 143),    // 6 turquesa
            new Color(33, 33, 33),     // 7 negro
            new Color(117, 117, 117)   // 8 gris
    };

    private Juego juego;
    private OyenteJuego oyente;
    private int filaHover = -1;
    private int columnaHover = -1;

    public PanelTablero() {
        setBackground(FONDO);
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                procesarClic(e);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                actualizarHover(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                filaHover = -1;
                columnaHover = -1;
                repaint();
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void setOyente(OyenteJuego oyente) {
        this.oyente = oyente;
    }

    public void setJuego(Juego juego) {
        this.juego = juego;
        Tablero t = juego.getTablero();
        setPreferredSize(new Dimension(t.getColumnas() * TAM_CASILLA + 2 * MARGEN,
                t.getFilas() * TAM_CASILLA + 2 * MARGEN));
        revalidate();
        repaint();
    }

    private void procesarClic(MouseEvent e) {
        if (juego == null || oyente == null) {
            return;
        }
        int columna = (e.getX() - MARGEN) / TAM_CASILLA;
        int fila = (e.getY() - MARGEN) / TAM_CASILLA;
        if (e.getX() < MARGEN || e.getY() < MARGEN || !juego.getTablero().estaDentro(fila, columna)) {
            return;
        }
        if (SwingUtilities.isRightMouseButton(e)) {
            oyente.alMarcar(fila, columna);
        } else if (SwingUtilities.isLeftMouseButton(e)) {
            oyente.alRevelar(fila, columna);
        }
    }

    private void actualizarHover(int x, int y) {
        if (juego == null) {
            return;
        }
        int columna = (x - MARGEN) / TAM_CASILLA;
        int fila = (y - MARGEN) / TAM_CASILLA;
        if (x < MARGEN || y < MARGEN || !juego.getTablero().estaDentro(fila, columna)) {
            fila = -1;
            columna = -1;
        }
        if (fila != filaHover || columna != columnaHover) {
            filaHover = fila;
            columnaHover = columna;
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (juego == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));

        Tablero tablero = juego.getTablero();
        for (int f = 0; f < tablero.getFilas(); f++) {
            for (int c = 0; c < tablero.getColumnas(); c++) {
                dibujarCasilla(g2, tablero.getCasilla(f, c),
                        MARGEN + c * TAM_CASILLA, MARGEN + f * TAM_CASILLA);
            }
        }
        g2.dispose();
    }

    private void dibujarCasilla(Graphics2D g, Casilla casilla, int x, int y) {
        EstadoJuego estado = juego.getEstado();
        boolean perdido = estado == EstadoJuego.PERDIDO;
        boolean ganado = estado == EstadoJuego.GANADO;
        int t = TAM_CASILLA - 2;
        int px = x + 1;
        int py = y + 1;

        if (casilla.estaRevelada()) {
            boolean explotada = casilla == juego.getMinaExplotada();
            g.setColor(explotada ? EXPLOTADA : REVELADA);
            g.fillRoundRect(px, py, t, t, 6, 6);
            if (casilla.tieneMina()) {
                dibujarMina(g, x, y);
            } else if (casilla.getMinasAdyacentes() > 0) {
                dibujarNumero(g, casilla.getMinasAdyacentes(), x, y);
            }
            return;
        }

        // Casilla oculta o marcada
        boolean hover = !juego.estaTerminado()
                && casilla.getFila() == filaHover && casilla.getColumna() == columnaHover;
        boolean mostrarMina = perdido && casilla.tieneMina() && !casilla.estaMarcada();
        if (mostrarMina) {
            g.setColor(REVELADA.darker());
            g.fillRoundRect(px, py, t, t, 6, 6);
            dibujarMina(g, x, y);
            return;
        }
        g.setColor(hover ? OCULTA_HOVER : OCULTA);
        g.fillRoundRect(px, py, t, t, 6, 6);
        g.setColor(OCULTA_BRILLO);
        g.drawLine(px + 3, py + 1, px + t - 4, py + 1);

        if (casilla.estaMarcada() || (ganado && casilla.tieneMina())) {
            dibujarBandera(g, x, y);
            if (perdido && !casilla.tieneMina()) {
                dibujarEquis(g, x, y); // bandera equivocada
            }
        }
    }

    private void dibujarNumero(Graphics2D g, int numero, int x, int y) {
        String texto = String.valueOf(numero);
        FontMetrics fm = g.getFontMetrics();
        g.setColor(COLOR_NUMERO[numero]);
        g.drawString(texto, x + (TAM_CASILLA - fm.stringWidth(texto)) / 2,
                y + (TAM_CASILLA - fm.getHeight()) / 2 + fm.getAscent());
    }

    private void dibujarMina(Graphics2D g, int x, int y) {
        int cx = x + TAM_CASILLA / 2;
        int cy = y + TAM_CASILLA / 2;
        int r = TAM_CASILLA / 4;
        g.setColor(new Color(33, 33, 33));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(cx - r - 3, cy, cx + r + 3, cy);
        g.drawLine(cx, cy - r - 3, cx, cy + r + 3);
        g.drawLine(cx - r, cy - r, cx + r, cy + r);
        g.drawLine(cx - r, cy + r, cx + r, cy - r);
        g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
        g.setColor(Color.WHITE);
        g.fillOval(cx - r / 2, cy - r / 2, r / 2 + 1, r / 2 + 1);
        g.setStroke(new BasicStroke(1f));
    }

    private void dibujarBandera(Graphics2D g, int x, int y) {
        int base = x + TAM_CASILLA / 2 - 2;
        g.setColor(new Color(33, 33, 33));
        g.fillRect(base, y + 7, 2, TAM_CASILLA - 14);
        g.fillRect(base - 5, y + TAM_CASILLA - 9, 12, 3);
        Polygon tela = new Polygon();
        tela.addPoint(base + 2, y + 7);
        tela.addPoint(base + 11, y + 11);
        tela.addPoint(base + 2, y + 15);
        g.setColor(new Color(244, 67, 54));
        g.fillPolygon(tela);
    }

    private void dibujarEquis(Graphics2D g, int x, int y) {
        g.setColor(new Color(255, 235, 59));
        g.setStroke(new BasicStroke(2.5f));
        g.drawLine(x + 6, y + 6, x + TAM_CASILLA - 6, y + TAM_CASILLA - 6);
        g.drawLine(x + 6, y + TAM_CASILLA - 6, x + TAM_CASILLA - 6, y + 6);
        g.setStroke(new BasicStroke(1f));
    }
}
