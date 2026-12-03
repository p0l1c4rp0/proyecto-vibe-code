package proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Duelo de tanques para 2 jugadores en el mismo teclado.
 * Jugador 1 (azul): mover con W A S D y disparar con F.
 * Jugador 2 (naranja): mover con las flechas y disparar con L.
 * Cada tanque tiene 3 vidas. Las paredes bloquean tanques y balas. ENTER reinicia al acabar.
 */
public class TanquesPanel extends JuegoBase {

    private static final int ANCHO = 700, ALTO = 500, HUD = 40;
    private static final int TAM = 36;             // lado del tanque
    private static final int VEL_TANQUE = 3, VEL_BALA = 8;
    private static final int ENFRIAMIENTO = 30;    // frames entre disparos (~0,5 s)
    private static final int VIDAS = 3;

    /** Datos de un tanque. Se usa la misma clase para los dos jugadores. */
    private static class Tanque {
        int x, y;
        int dx, dy;                 // hacia dónde apunta el cañón
        int vidas = VIDAS;
        int enfriamiento;
        boolean arriba, abajo, izquierda, derecha;
        final Color color;

        Tanque(Color color) { this.color = color; }

        Rectangle rect() { return new Rectangle(x, y, TAM, TAM); }
    }

    private static class Bala {
        int x, y, dx, dy;
        Tanque dueno;
    }

    private final Rectangle[] paredes = {
        new Rectangle(330, 90, 40, 130),
        new Rectangle(330, 280, 40, 130),
        new Rectangle(140, 215, 100, 70),
        new Rectangle(460, 215, 100, 70),
        new Rectangle(50, 60, 60, 30),
        new Rectangle(590, 410, 60, 30)
    };

    private final Tanque j1 = new Tanque(new Color(66, 165, 245));
    private final Tanque j2 = new Tanque(new Color(255, 167, 38));
    private final ArrayList<Bala> balas = new ArrayList<>();
    private boolean terminado;
    private Tanque ganador;

    private final Timer timer = new Timer(16, e -> {
        actualizar();
        repaint();
    });

    public TanquesPanel() {
        setPreferredSize(new Dimension(ANCHO, ALTO + HUD));
        setBackground(new Color(38, 50, 56));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { tecla(e.getKeyCode(), true); }
            @Override public void keyReleased(KeyEvent e) { tecla(e.getKeyCode(), false); }
        });
    }

    @Override public String getNombre() { return "Duelo de Tanques - 2 jugadores"; }

    @Override
    public void iniciar() {
        j1.vidas = j2.vidas = VIDAS;
        terminado = false;
        ganador = null;
        colocarTanques();
        timer.start();
    }

    @Override public void detener() { timer.stop(); }

    /** Devuelve los tanques a sus esquinas de salida y borra las balas. */
    private void colocarTanques() {
        j1.x = 40;
        j1.y = (ALTO - TAM) / 2;
        j1.dx = 1; j1.dy = 0;
        j2.x = ANCHO - 40 - TAM;
        j2.y = (ALTO - TAM) / 2;
        j2.dx = -1; j2.dy = 0;
        j1.enfriamiento = j2.enfriamiento = 0;
        balas.clear();
    }

    private void tecla(int t, boolean pulsada) {
        // Jugador 1
        if (t == KeyEvent.VK_W) j1.arriba = pulsada;
        else if (t == KeyEvent.VK_S) j1.abajo = pulsada;
        else if (t == KeyEvent.VK_A) j1.izquierda = pulsada;
        else if (t == KeyEvent.VK_D) j1.derecha = pulsada;
        else if (pulsada && t == KeyEvent.VK_F) disparar(j1);
        // Jugador 2
        else if (t == KeyEvent.VK_UP) j2.arriba = pulsada;
        else if (t == KeyEvent.VK_DOWN) j2.abajo = pulsada;
        else if (t == KeyEvent.VK_LEFT) j2.izquierda = pulsada;
        else if (t == KeyEvent.VK_RIGHT) j2.derecha = pulsada;
        else if (pulsada && t == KeyEvent.VK_L) disparar(j2);
        // Reinicio
        else if (pulsada && t == KeyEvent.VK_ENTER && terminado) iniciar();
    }

    private void disparar(Tanque t) {
        if (terminado || t.enfriamiento > 0) return;
        Bala b = new Bala();
        b.dueno = t;
        b.dx = t.dx;
        b.dy = t.dy;
        // La bala sale desde la punta del cañón
        b.x = t.x + TAM / 2 + t.dx * (TAM / 2 + 4);
        b.y = t.y + TAM / 2 + t.dy * (TAM / 2 + 4);
        balas.add(b);
        t.enfriamiento = ENFRIAMIENTO;
    }

    private void actualizar() {
        if (terminado) return;
        mover(j1, j2);
        mover(j2, j1);
        if (j1.enfriamiento > 0) j1.enfriamiento--;
        if (j2.enfriamiento > 0) j2.enfriamiento--;
        moverBalas();
    }

    /** Mueve el tanque 'quien' en la dirección de las teclas pulsadas, si no choca. */
    private void mover(Tanque quien, Tanque otro) {
        int mx = 0, my = 0;
        if (quien.arriba) my = -1;
        else if (quien.abajo) my = 1;
        else if (quien.izquierda) mx = -1;
        else if (quien.derecha) mx = 1;
        if (mx == 0 && my == 0) return;

        quien.dx = mx; // aunque no pueda avanzar, el cañón gira hacia donde se pulsa
        quien.dy = my;
        Rectangle destino = new Rectangle(quien.x + mx * VEL_TANQUE, quien.y + my * VEL_TANQUE, TAM, TAM);
        if (!chocaConEscenario(destino) && !destino.intersects(otro.rect())) {
            quien.x = destino.x;
            quien.y = destino.y;
        }
    }

    private boolean chocaConEscenario(Rectangle r) {
        if (r.x < 0 || r.y < 0 || r.x + r.width > ANCHO || r.y + r.height > ALTO) return true;
        for (Rectangle pared : paredes) {
            if (r.intersects(pared)) return true;
        }
        return false;
    }

    private void moverBalas() {
        Iterator<Bala> it = balas.iterator();
        while (it.hasNext()) {
            Bala b = it.next();
            b.x += b.dx * VEL_BALA;
            b.y += b.dy * VEL_BALA;
            Rectangle zona = new Rectangle(b.x - 3, b.y - 3, 6, 6);

            if (chocaConEscenario(zona)) { // pared o borde: la bala desaparece
                it.remove();
                continue;
            }
            Tanque enemigo = (b.dueno == j1) ? j2 : j1;
            if (zona.intersects(enemigo.rect())) {
                enemigo.vidas--;
                if (enemigo.vidas <= 0) {
                    terminado = true;
                    ganador = b.dueno;
                    balas.clear();
                } else {
                    colocarTanques(); // se reinicia la posición tras cada impacto
                }
                return; // la lista de balas ha cambiado: se sale del bucle
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Barra superior con las vidas
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(j1.color);
        g2.drawString("J1 (WASD + F)   Vidas: " + j1.vidas, 12, 26);
        g2.setColor(j2.color);
        String t2 = "J2 (flechas + L)   Vidas: " + j2.vidas;
        g2.drawString(t2, ANCHO - 12 - g2.getFontMetrics().stringWidth(t2), 26);

        g2.translate(0, HUD); // (0,0) pasa a ser la esquina del campo

        g2.setColor(new Color(55, 71, 79));
        g2.fillRect(0, 0, ANCHO, ALTO);

        g2.setColor(new Color(144, 164, 174));
        for (Rectangle pared : paredes) g2.fillRect(pared.x, pared.y, pared.width, pared.height);

        dibujarTanque(g2, j1);
        dibujarTanque(g2, j2);

        g2.setColor(Color.WHITE);
        for (Bala b : balas) g2.fillOval(b.x - 4, b.y - 4, 8, 8);

        if (terminado) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, ANCHO, ALTO);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 36));
            centrar(g2, "¡Gana el Jugador " + (ganador == j1 ? "1" : "2") + "!", ALTO / 2 - 5);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            centrar(g2, "Pulsa ENTER para jugar otra vez", ALTO / 2 + 30);
        }
    }

    private void dibujarTanque(Graphics2D g2, Tanque t) {
        int cx = t.x + TAM / 2, cy = t.y + TAM / 2;
        // Cañón
        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(8));
        g2.drawLine(cx, cy, cx + t.dx * (TAM / 2 + 4), cy + t.dy * (TAM / 2 + 4));
        g2.setStroke(new BasicStroke(1));
        // Cuerpo
        g2.setColor(t.color);
        g2.fillRoundRect(t.x, t.y, TAM, TAM, 8, 8);
        g2.setColor(t.color.darker());
        g2.fillOval(cx - 8, cy - 8, 16, 16);
    }

    private void centrar(Graphics2D g2, String texto, int y) {
        g2.drawString(texto, (ANCHO - g2.getFontMetrics().stringWidth(texto)) / 2, y);
    }
}