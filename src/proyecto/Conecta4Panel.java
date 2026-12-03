package proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Conecta 4 por turnos con el ratón. Se mueve el ratón sobre una columna y se hace clic
 * para soltar la ficha. Gana quien junte 4 en línea (horizontal, vertical o diagonal).
 */
public class Conecta4Panel extends JuegoBase {

    private static final int FILAS = 6, COLUMNAS = 7, CELDA = 80, CABECERA = 90;
    private static final Color COLOR_J1 = new Color(229, 57, 53);   // rojo
    private static final Color COLOR_J2 = new Color(253, 216, 53);  // amarillo
    private static final Color FONDO = new Color(25, 25, 40);

    private final int[][] tablero = new int[FILAS][COLUMNAS]; // 0 = vacío, 1 = J1, 2 = J2
    private final List<Point> ganadoras = new ArrayList<>();
    private int turno, inicia = 1;
    private int victorias1, victorias2;
    private int columnaRaton = -1;
    private boolean terminado;
    private int ganador; // 0 = empate

    public Conecta4Panel() {
        setPreferredSize(new Dimension(COLUMNAS * CELDA, FILAS * CELDA + CABECERA));
        setBackground(FONDO);
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                columnaRaton = Math.max(0, Math.min(COLUMNAS - 1, e.getX() / CELDA));
                repaint();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { columnaRaton = -1; repaint(); }
            @Override public void mousePressed(MouseEvent e) {
                if (terminado) {
                    nuevaPartida();
                } else {
                    soltarFicha(Math.max(0, Math.min(COLUMNAS - 1, e.getX() / CELDA)));
                }
                repaint();
            }
        });
    }

    @Override public String getNombre() { return "Conecta 4 - 2 jugadores"; }

    @Override
    public void iniciar() {
        victorias1 = victorias2 = 0;
        inicia = 1;
        nuevaPartida();
    }

    @Override public void detener() { }

    private void nuevaPartida() {
        for (int[] fila : tablero) java.util.Arrays.fill(fila, 0);
        ganadoras.clear();
        terminado = false;
        ganador = 0;
        turno = inicia;
        inicia = 3 - inicia; // en la siguiente partida empieza el otro jugador
        repaint();
    }

    private void soltarFicha(int col) {
        // La ficha cae hasta la fila libre más baja de esa columna
        for (int f = FILAS - 1; f >= 0; f--) {
            if (tablero[f][col] == 0) {
                tablero[f][col] = turno;
                comprobarFinal(f, col);
                return;
            }
        }
        // columna llena: no pasa nada y no se cambia de turno
    }

    private void comprobarFinal(int fila, int col) {
        // 4 direcciones: horizontal, vertical, diagonal \ y diagonal /
        int[][] direcciones = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        for (int[] d : direcciones) {
            List<Point> linea = new ArrayList<>();
            linea.add(new Point(col, fila));
            contarHacia(fila, col, d[0], d[1], linea);   // en un sentido
            contarHacia(fila, col, -d[0], -d[1], linea); // y en el contrario
            if (linea.size() >= 4) {
                ganadoras.addAll(linea);
                terminado = true;
                ganador = turno;
                if (turno == 1) victorias1++; else victorias2++;
                return;
            }
        }
        if (tableroLleno()) {
            terminado = true;
            ganador = 0;
        } else {
            turno = 3 - turno; // 1 -> 2, 2 -> 1
        }
    }

    private void contarHacia(int fila, int col, int df, int dc, List<Point> linea) {
        int f = fila + df, c = col + dc;
        while (f >= 0 && f < FILAS && c >= 0 && c < COLUMNAS && tablero[f][c] == turno) {
            linea.add(new Point(c, f));
            f += df;
            c += dc;
        }
    }

    private boolean tableroLleno() {
        for (int c = 0; c < COLUMNAS; c++) if (tablero[0][c] == 0) return false;
        return true;
    }

    private Color colorDe(int jugador) { return jugador == 1 ? COLOR_J1 : COLOR_J2; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cabecera: texto de turno y marcador
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        String texto;
        if (!terminado) texto = "Turno del Jugador " + turno + (turno == 1 ? " (rojo)" : " (amarillo)");
        else if (ganador == 0) texto = "¡Empate!  Clic para otra partida";
        else texto = "¡Gana el Jugador " + ganador + "!  Clic para otra partida";
        g2.setColor(terminado && ganador != 0 ? colorDe(ganador) : Color.WHITE);
        g2.drawString(texto, 15, 28);
        g2.setColor(Color.WHITE);
        String marcador = "J1: " + victorias1 + "   J2: " + victorias2;
        g2.drawString(marcador, COLUMNAS * CELDA - 15 - g2.getFontMetrics().stringWidth(marcador), 28);

        // Ficha "fantasma" encima de la columna donde está el ratón
        if (!terminado && columnaRaton >= 0) {
            g2.setColor(colorDe(turno));
            g2.fillOval(columnaRaton * CELDA + 10, 38, CELDA - 20, CELDA - 20);
        }

        // Tablero azul con los huecos
        g2.setColor(new Color(30, 70, 160));
        g2.fillRoundRect(0, CABECERA, COLUMNAS * CELDA, FILAS * CELDA, 20, 20);
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                int x = c * CELDA + 8, y = CABECERA + f * CELDA + 8, d = CELDA - 16;
                g2.setColor(tablero[f][c] == 0 ? FONDO : colorDe(tablero[f][c]));
                g2.fillOval(x, y, d, d);
            }
        }

        // Resaltar las 4 fichas ganadoras
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4));
        for (Point p : ganadoras) {
            g2.drawOval(p.x * CELDA + 8, CABECERA + p.y * CELDA + 8, CELDA - 16, CELDA - 16);
        }
    }
}