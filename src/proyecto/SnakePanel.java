package proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

/** Snake clásico sobre una cuadrícula. Se mueve con flechas o WASD. */
public class SnakePanel extends JuegoBase implements ActionListener {

    private static final int CELDA = 20, COLUMNAS = 25, FILAS = 25, HUD = 30;

    private final LinkedList<Point> serpiente = new LinkedList<>(); // la cabeza es el primer elemento
    private final Random azar = new Random();
    private final Timer timer = new Timer(110, this);
    private Point comida;
    private int dx, dy;                 // dirección que se está aplicando
    private int proximoDx, proximoDy;   // dirección pedida por el jugador
    private int puntos;
    private boolean terminado;

    public SnakePanel() {
        setPreferredSize(new Dimension(COLUMNAS * CELDA, FILAS * CELDA + HUD));
        setBackground(new Color(20, 20, 30));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                teclaPulsada(e.getKeyCode());
            }
        });
    }

    @Override public String getNombre() { return "Snake"; }

    @Override
    public void iniciar() {
        serpiente.clear();
        for (int i = 0; i < 3; i++) serpiente.add(new Point(COLUMNAS / 2 - i, FILAS / 2));
        dx = proximoDx = 1;
        dy = proximoDy = 0;
        puntos = 0;
        terminado = false;
        timer.setDelay(110);
        colocarComida();
        timer.start();
        repaint();
    }

    @Override public void detener() { timer.stop(); }

    private void teclaPulsada(int tecla) {
        if (terminado) {
            if (tecla == KeyEvent.VK_ENTER || tecla == KeyEvent.VK_R) iniciar();
            return;
        }
        // Se compara con la dirección ACTUAL para impedir el giro de 180º (autochoque).
        if ((tecla == KeyEvent.VK_UP || tecla == KeyEvent.VK_W) && dy == 0) { proximoDx = 0; proximoDy = -1; }
        if ((tecla == KeyEvent.VK_DOWN || tecla == KeyEvent.VK_S) && dy == 0) { proximoDx = 0; proximoDy = 1; }
        if ((tecla == KeyEvent.VK_LEFT || tecla == KeyEvent.VK_A) && dx == 0) { proximoDx = -1; proximoDy = 0; }
        if ((tecla == KeyEvent.VK_RIGHT || tecla == KeyEvent.VK_D) && dx == 0) { proximoDx = 1; proximoDy = 0; }
    }

    private void colocarComida() {
        Point p;
        do {
            p = new Point(azar.nextInt(COLUMNAS), azar.nextInt(FILAS));
        } while (serpiente.contains(p));
        comida = p;
    }

    /** Cada "tick" del timer es un paso del juego. */
    @Override
    public void actionPerformed(ActionEvent e) {
        dx = proximoDx;
        dy = proximoDy;
        Point cabeza = serpiente.getFirst();
        Point nueva = new Point(cabeza.x + dx, cabeza.y + dy);

        // Choque con las paredes
        if (nueva.x < 0 || nueva.x >= COLUMNAS || nueva.y < 0 || nueva.y >= FILAS) {
            finDelJuego();
            return;
        }

        boolean come = nueva.equals(comida);
        if (!come) serpiente.removeLast(); // si no come, la cola avanza (no crece)

        // Choque con el propio cuerpo
        if (serpiente.contains(nueva)) {
            finDelJuego();
            return;
        }
        serpiente.addFirst(nueva);

        if (come) {
            puntos += 10;
            colocarComida();
            // Cada comida acelera un poco el juego (mínimo 50 ms)
            timer.setDelay(Math.max(50, 110 - puntos / 10 * 2));
        }
        repaint();
    }

    private void finDelJuego() {
        terminado = true;
        timer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // HUD
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Puntos: " + puntos, 10, 21);

        g2.translate(0, HUD); // a partir de aquí (0,0) es la esquina del tablero

        // Comida
        g2.setColor(new Color(239, 83, 80));
        g2.fillOval(comida.x * CELDA + 2, comida.y * CELDA + 2, CELDA - 4, CELDA - 4);

        // Serpiente
        for (int i = 0; i < serpiente.size(); i++) {
            Point p = serpiente.get(i);
            g2.setColor(i == 0 ? new Color(129, 199, 132) : new Color(67, 160, 71));
            g2.fillRoundRect(p.x * CELDA + 1, p.y * CELDA + 1, CELDA - 2, CELDA - 2, 6, 6);
        }

        if (terminado) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, COLUMNAS * CELDA, FILAS * CELDA);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 34));
            centrar(g2, "GAME OVER", 220);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            centrar(g2, "Puntos: " + puntos, 255);
            centrar(g2, "Pulsa ENTER para reiniciar", 285);
        }
    }

    private void centrar(Graphics2D g2, String texto, int y) {
        int x = (COLUMNAS * CELDA - g2.getFontMetrics().stringWidth(texto)) / 2;
        g2.drawString(texto, x, y);
    }
}
