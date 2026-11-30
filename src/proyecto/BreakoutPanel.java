package proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Breakout / Arkanoid. Pala con ratón o flechas, ESPACIO (o clic) lanza la bola.
 * Usa un bucle de juego a ~60 fps y física con números decimales (double).
 */
public class BreakoutPanel extends JuegoBase {

    private static final int ANCHO = 600, ALTO = 500;
    private static final int FILAS = 6, COLUMNAS = 10;
    private static final int LADRILLO_W = ANCHO / COLUMNAS, LADRILLO_H = 22, MARGEN_SUP = 50;
    private static final int RADIO = 8, PALA_W = 90, PALA_H = 12, PALA_Y = ALTO - 30;
    private static final double VELOCIDAD = 5.5;

    private final Color[] coloresFila = {
        new Color(229, 57, 53), new Color(251, 140, 0), new Color(253, 216, 53),
        new Color(67, 160, 71), new Color(30, 136, 229), new Color(142, 36, 170)
    };

    private final boolean[][] ladrillos = new boolean[FILAS][COLUMNAS];
    private double bolaX, bolaY, velX, velY;
    private int palaX;
    private int vidas, puntos, restantes;
    private boolean lanzada, terminado, victoria;
    private boolean izquierda, derecha;

    private final Timer timer = new Timer(16, e -> {
        actualizar();
        repaint();
    });

    public BreakoutPanel() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setBackground(new Color(18, 18, 28));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                int t = e.getKeyCode();
                if (t == KeyEvent.VK_LEFT || t == KeyEvent.VK_A) izquierda = true;
                else if (t == KeyEvent.VK_RIGHT || t == KeyEvent.VK_D) derecha = true;
                else if (t == KeyEvent.VK_SPACE) lanzar();
                else if ((t == KeyEvent.VK_ENTER || t == KeyEvent.VK_R) && terminado) iniciar();
            }
            @Override public void keyReleased(KeyEvent e) {
                int t = e.getKeyCode();
                if (t == KeyEvent.VK_LEFT || t == KeyEvent.VK_A) izquierda = false;
                else if (t == KeyEvent.VK_RIGHT || t == KeyEvent.VK_D) derecha = false;
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { moverPala(e.getX() - PALA_W / 2); }
            @Override public void mouseDragged(MouseEvent e) { moverPala(e.getX() - PALA_W / 2); }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                lanzar();
            }
        });
    }

    @Override public String getNombre() { return "Breakout"; }

    @Override
    public void iniciar() {
        for (boolean[] fila : ladrillos) java.util.Arrays.fill(fila, true);
        restantes = FILAS * COLUMNAS;
        vidas = 3;
        puntos = 0;
        terminado = false;
        victoria = false;
        palaX = (ANCHO - PALA_W) / 2;
        prepararBola();
        timer.start();
    }

    @Override public void detener() { timer.stop(); }

    private void prepararBola() {
        lanzada = false;
        bolaX = palaX + PALA_W / 2.0;
        bolaY = PALA_Y - RADIO;
    }

    private void lanzar() {
        if (!lanzada && !terminado) {
            lanzada = true;
            // Sale hacia arriba con un ángulo ligeramente aleatorio
            double angulo = Math.toRadians(-60 + Math.random() * 120);
            velX = VELOCIDAD * Math.sin(angulo);
            velY = -VELOCIDAD * Math.cos(angulo);
        }
    }

    private void moverPala(int x) {
        palaX = Math.max(0, Math.min(ANCHO - PALA_W, x));
    }

    private void actualizar() {
        if (terminado) return;

        if (izquierda) moverPala(palaX - 8);
        if (derecha) moverPala(palaX + 8);

        // Antes de lanzar, la bola va pegada a la pala
        if (!lanzada) {
            bolaX = palaX + PALA_W / 2.0;
            bolaY = PALA_Y - RADIO;
            return;
        }

        bolaX += velX;
        bolaY += velY;

        // Rebote en paredes y techo
        if (bolaX < RADIO) { bolaX = RADIO; velX = Math.abs(velX); }
        if (bolaX > ANCHO - RADIO) { bolaX = ANCHO - RADIO; velX = -Math.abs(velX); }
        if (bolaY < RADIO) { bolaY = RADIO; velY = Math.abs(velY); }

        // Rebote en la pala: el ángulo depende de DÓNDE golpea (centro = recto, bordes = inclinado)
        if (velY > 0 && bolaY + RADIO >= PALA_Y && bolaY + RADIO <= PALA_Y + PALA_H + velY
                && bolaX >= palaX && bolaX <= palaX + PALA_W) {
            double posicion = (bolaX - (palaX + PALA_W / 2.0)) / (PALA_W / 2.0); // -1 .. 1
            double angulo = posicion * Math.toRadians(60);
            double velocidad = Math.hypot(velX, velY);
            velX = velocidad * Math.sin(angulo);
            velY = -velocidad * Math.cos(angulo);
            bolaY = PALA_Y - RADIO;
        }

        // Colisión con ladrillos: se mira en qué casilla está el centro de la bola
        int col = (int) (bolaX / LADRILLO_W);
        int fila = (int) ((bolaY - MARGEN_SUP) / LADRILLO_H);
        if (fila >= 0 && fila < FILAS && col >= 0 && col < COLUMNAS && ladrillos[fila][col]) {
            ladrillos[fila][col] = false;
            restantes--;
            puntos += 10 * (FILAS - fila); // las filas de arriba valen más
            velY = -velY;
            // Cada ladrillo acelera un poquito la bola
            velX *= 1.01;
            velY *= 1.01;
            if (restantes == 0) {
                victoria = true;
                terminado = true;
            }
        }

        // Se cae por abajo
        if (bolaY > ALTO + RADIO) {
            vidas--;
            if (vidas <= 0) terminado = true;
            else prepararBola();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Ladrillos
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                if (ladrillos[f][c]) {
                    g2.setColor(coloresFila[f]);
                    g2.fillRoundRect(c * LADRILLO_W + 2, MARGEN_SUP + f * LADRILLO_H + 2,
                            LADRILLO_W - 4, LADRILLO_H - 4, 6, 6);
                }
            }
        }

        // Pala y bola
        g2.setColor(new Color(224, 224, 224));
        g2.fillRoundRect(palaX, PALA_Y, PALA_W, PALA_H, 10, 10);
        g2.setColor(Color.WHITE);
        g2.fillOval((int) (bolaX - RADIO), (int) (bolaY - RADIO), RADIO * 2, RADIO * 2);

        // HUD
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("Puntos: " + puntos, 10, 25);
        String textoVidas = "Vidas: " + vidas;
        g2.drawString(textoVidas, ANCHO - 10 - g2.getFontMetrics().stringWidth(textoVidas), 25);

        if (!lanzada && !terminado) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
            centrar(g2, "ESPACIO o clic para lanzar", ALTO - 70);
        }
        if (terminado) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, ANCHO, ALTO);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 34));
            centrar(g2, victoria ? "¡HAS GANADO!" : "GAME OVER", 230);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            centrar(g2, "Puntos: " + puntos, 265);
            centrar(g2, "Pulsa ENTER para jugar otra vez", 295);
        }
    }

    private void centrar(Graphics2D g2, String texto, int y) {
        g2.drawString(texto, (ANCHO - g2.getFontMetrics().stringWidth(texto)) / 2, y);
    }
}

