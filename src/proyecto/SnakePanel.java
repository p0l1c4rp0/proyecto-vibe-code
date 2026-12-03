package proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

/**
 * Snake de 2 jugadores en el mismo tablero.
 * Jugador 1 (verde): W A S D.  Jugador 2 (azul): flechas.
 * Pierde el que choque con una pared, consigo mismo o con la otra serpiente.
 * Se acumulan victorias entre rondas. ENTER empieza la siguiente ronda.
 */
public class SnakePanel extends JuegoBase implements ActionListener {

    private static final int CELDA = 20, COLUMNAS = 32, FILAS = 24, HUD = 34;

    /** Toda la información de UNA serpiente. Así no se duplica código para el jugador 2. */
    private static class Serpiente {
        final LinkedList<Point> cuerpo = new LinkedList<>(); // la cabeza es el primer elemento
        final Color colorCabeza, colorCuerpo;
        int dx, dy, proxDx, proxDy;
        int victorias, comidas;

        Serpiente(Color cabeza, Color cuerpo) {
            this.colorCabeza = cabeza;
            this.colorCuerpo = cuerpo;
        }

        void reiniciar(int x, int y, int dirX) {
            cuerpo.clear();
            for (int i = 0; i < 3; i++) cuerpo.add(new Point(x - dirX * i, y));
            dx = proxDx = dirX;
            dy = proxDy = 0;
            comidas = 0;
        }

        /** Pide un giro; se ignora si es dar la vuelta completa (180º). */
        void girar(int nuevoDx, int nuevoDy) {
            if (nuevoDx == -dx && nuevoDy == -dy) return;
            proxDx = nuevoDx;
            proxDy = nuevoDy;
        }

        /** Aplica el giro pedido y devuelve dónde acabará la cabeza en este paso. */
        Point siguienteCabeza() {
            dx = proxDx;
            dy = proxDy;
            Point cabeza = cuerpo.getFirst();
            return new Point(cabeza.x + dx, cabeza.y + dy);
        }
    }

    private final Serpiente j1 = new Serpiente(new Color(129, 199, 132), new Color(56, 142, 60));
    private final Serpiente j2 = new Serpiente(new Color(100, 181, 246), new Color(25, 118, 210));
    private final Random azar = new Random();
    private final Timer timer = new Timer(100, this);
    private Point comida;
    private boolean terminado;
    private String mensajeFinal = "";

    public SnakePanel() {
        setPreferredSize(new Dimension(COLUMNAS * CELDA, FILAS * CELDA + HUD));
        setBackground(new Color(20, 20, 30));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { tecla(e.getKeyCode()); }
        });
    }

    @Override public String getNombre() { return "Snake Duelo - 2 jugadores"; }

    @Override
    public void iniciar() {
        j1.victorias = j2.victorias = 0;
        nuevaRonda();
    }

    @Override public void detener() { timer.stop(); }

    private void nuevaRonda() {
        j1.reiniciar(5, FILAS / 2, 1);
        j2.reiniciar(COLUMNAS - 6, FILAS / 2, -1);
        terminado = false;
        colocarComida();
        timer.start();
        repaint();
    }

    private void tecla(int t) {
        if (terminado) {
            if (t == KeyEvent.VK_ENTER) nuevaRonda();
            return;
        }
        // Jugador 1
        if (t == KeyEvent.VK_W) j1.girar(0, -1);
        else if (t == KeyEvent.VK_S) j1.girar(0, 1);
        else if (t == KeyEvent.VK_A) j1.girar(-1, 0);
        else if (t == KeyEvent.VK_D) j1.girar(1, 0);
        // Jugador 2
        else if (t == KeyEvent.VK_UP) j2.girar(0, -1);
        else if (t == KeyEvent.VK_DOWN) j2.girar(0, 1);
        else if (t == KeyEvent.VK_LEFT) j2.girar(-1, 0);
        else if (t == KeyEvent.VK_RIGHT) j2.girar(1, 0);
    }

    private void colocarComida() {
        Point p;
        do {
            p = new Point(azar.nextInt(COLUMNAS), azar.nextInt(FILAS));
        } while (j1.cuerpo.contains(p) || j2.cuerpo.contains(p));
        comida = p;
    }

    /** Un paso del juego: se mueven las dos serpientes a la vez y se comprueban los choques. */
    @Override
    public void actionPerformed(ActionEvent e) {
        Point nueva1 = j1.siguienteCabeza();
        Point nueva2 = j2.siguienteCabeza();
        boolean come1 = nueva1.equals(comida);
        boolean come2 = nueva2.equals(comida);

        // Si no comen, la cola avanza (la serpiente no crece)
        if (!come1) j1.cuerpo.removeLast();
        if (!come2) j2.cuerpo.removeLast();

        boolean muere1 = choca(nueva1, j1, j2, nueva2);
        boolean muere2 = choca(nueva2, j2, j1, nueva1);

        if (!muere1) { j1.cuerpo.addFirst(nueva1); if (come1) j1.comidas++; }
        if (!muere2) { j2.cuerpo.addFirst(nueva2); if (come2) j2.comidas++; }

        if (muere1 || muere2) {
            terminado = true;
            timer.stop();
            if (muere1 && muere2) {
                mensajeFinal = "¡Empate!";
            } else if (muere1) {
                j2.victorias++;
                mensajeFinal = "¡Gana el Jugador 2!";
            } else {
                j1.victorias++;
                mensajeFinal = "¡Gana el Jugador 1!";
            }
        } else if (come1 || come2) {
            colocarComida();
        }
        repaint();
    }

    /** ¿Choca la nueva cabeza 'n' de la serpiente 'propia'? */
    private boolean choca(Point n, Serpiente propia, Serpiente otra, Point nuevaCabezaOtra) {
        boolean fuera = n.x < 0 || n.x >= COLUMNAS || n.y < 0 || n.y >= FILAS;
        return fuera
                || propia.cuerpo.contains(n)
                || otra.cuerpo.contains(n)
                || n.equals(nuevaCabezaOtra); // choque frontal: las dos cabezas en la misma casilla
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Marcador
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(j1.colorCabeza);
        g2.drawString("J1 (WASD)  Victorias: " + j1.victorias + "  Comida: " + j1.comidas, 10, 22);
        g2.setColor(j2.colorCabeza);
        String t2 = "J2 (flechas)  Victorias: " + j2.victorias + "  Comida: " + j2.comidas;
        g2.drawString(t2, COLUMNAS * CELDA - 10 - g2.getFontMetrics().stringWidth(t2), 22);

        g2.translate(0, HUD);

        g2.setColor(new Color(239, 83, 80));
        g2.fillOval(comida.x * CELDA + 2, comida.y * CELDA + 2, CELDA - 4, CELDA - 4);

        dibujar(g2, j1);
        dibujar(g2, j2);

        if (terminado) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, COLUMNAS * CELDA, FILAS * CELDA);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 34));
            centrar(g2, mensajeFinal, 220);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            centrar(g2, "Pulsa ENTER para la siguiente ronda", 255);
        }
    }

    private void dibujar(Graphics2D g2, Serpiente s) {
        for (int i = 0; i < s.cuerpo.size(); i++) {
            Point p = s.cuerpo.get(i);
            g2.setColor(i == 0 ? s.colorCabeza : s.colorCuerpo);
            g2.fillRoundRect(p.x * CELDA + 1, p.y * CELDA + 1, CELDA - 2, CELDA - 2, 6, 6);
        }
    }

    private void centrar(Graphics2D g2, String texto, int y) {
        g2.drawString(texto, (COLUMNAS * CELDA - g2.getFontMetrics().stringWidth(texto)) / 2, y);
    }
}