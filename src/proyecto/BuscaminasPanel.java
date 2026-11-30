package proyecto;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

/**
 * Buscaminas 10x10 con 15 minas.
 * Clic izquierdo: abrir casilla. Clic derecho: poner/quitar bandera.
 * La primera casilla abierta nunca tiene mina.
 */
public class BuscaminasPanel extends JuegoBase {

    private static final int FILAS = 10, COLUMNAS = 10, MINAS = 15;
    private static final Color[] COLOR_NUMERO = {
        null, new Color(25, 118, 210), new Color(56, 142, 60), new Color(211, 47, 47),
        new Color(74, 20, 140), new Color(183, 28, 28), new Color(0, 131, 143),
        Color.BLACK, Color.GRAY
    };
    private static final Color TAPADA = new Color(144, 164, 174);
    private static final Color ABIERTA = new Color(236, 239, 241);

    private final JButton[][] botones = new JButton[FILAS][COLUMNAS];
    private final boolean[][] mina = new boolean[FILAS][COLUMNAS];
    private final int[][] vecinas = new int[FILAS][COLUMNAS]; // minas alrededor de cada casilla
    private final boolean[][] abierta = new boolean[FILAS][COLUMNAS];
    private final boolean[][] bandera = new boolean[FILAS][COLUMNAS];
    private final JLabel info = new JLabel("", SwingConstants.CENTER);
    private final Random azar = new Random();

    private boolean minasColocadas, terminado;
    private int abiertas, banderas, segundos;
    private final Timer reloj = new Timer(1000, e -> { segundos++; actualizarInfo(""); });

    public BuscaminasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton nueva = new JButton("Nueva partida");
        nueva.setFocusable(false);
        nueva.addActionListener(e -> iniciar());
        info.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel arriba = new JPanel(new BorderLayout(10, 0));
        arriba.add(info, BorderLayout.CENTER);
        arriba.add(nueva, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new GridLayout(FILAS, COLUMNAS, 2, 2));
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                final int fila = f, col = c;
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(42, 42));
                b.setMargin(new Insets(0, 0, 0, 0));
                b.setFont(new Font("SansSerif", Font.BOLD, 18));
                b.setOpaque(true);
                b.setFocusPainted(false);
                // Se usa MouseListener (y no ActionListener) para distinguir clic derecho e izquierdo
                b.addMouseListener(new MouseAdapter() {
                    @Override public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) alternarBandera(fila, col);
                        else if (SwingUtilities.isLeftMouseButton(e)) clicIzquierdo(fila, col);
                    }
                });
                botones[f][c] = b;
                rejilla.add(b);
            }
        }
        add(rejilla, BorderLayout.CENTER);
    }

    @Override public String getNombre() { return "Buscaminas"; }

    @Override
    public void iniciar() {
        reloj.stop();
        minasColocadas = false;
        terminado = false;
        abiertas = banderas = segundos = 0;
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                mina[f][c] = abierta[f][c] = bandera[f][c] = false;
                vecinas[f][c] = 0;
                botones[f][c].setText("");
                botones[f][c].setBackground(TAPADA);
            }
        }
        actualizarInfo("");
    }

    @Override public void detener() { reloj.stop(); }

    /** Las minas se colocan en el primer clic para garantizar que ese clic (y su entorno) es seguro. */
    private void colocarMinas(int fSegura, int cSegura) {
        int colocadas = 0;
        while (colocadas < MINAS) {
            int f = azar.nextInt(FILAS), c = azar.nextInt(COLUMNAS);
            boolean cercaDelPrimerClic = Math.abs(f - fSegura) <= 1 && Math.abs(c - cSegura) <= 1;
            if (!mina[f][c] && !cercaDelPrimerClic) {
                mina[f][c] = true;
                colocadas++;
            }
        }
        for (int f = 0; f < FILAS; f++)
            for (int c = 0; c < COLUMNAS; c++)
                vecinas[f][c] = contarVecinas(f, c);
        minasColocadas = true;
    }

    private int contarVecinas(int fila, int col) {
        int total = 0;
        for (int df = -1; df <= 1; df++)
            for (int dc = -1; dc <= 1; dc++) {
                int f = fila + df, c = col + dc;
                if (dentro(f, c) && mina[f][c]) total++;
            }
        return total;
    }

    private boolean dentro(int f, int c) { return f >= 0 && f < FILAS && c >= 0 && c < COLUMNAS; }

    private void clicIzquierdo(int f, int c) {
        if (terminado || bandera[f][c] || abierta[f][c]) return;
        if (!minasColocadas) {
            colocarMinas(f, c);
            reloj.start();
        }
        if (mina[f][c]) {
            perder(f, c);
            return;
        }
        abrir(f, c);
        if (abiertas == FILAS * COLUMNAS - MINAS) ganar();
        else actualizarInfo("");
    }

    /** Abre una casilla. Si no tiene minas alrededor (0), abre también las vecinas (recursión). */
    private void abrir(int f, int c) {
        if (!dentro(f, c) || abierta[f][c] || bandera[f][c]) return;
        abierta[f][c] = true;
        abiertas++;
        JButton b = botones[f][c];
        b.setBackground(ABIERTA);
        if (vecinas[f][c] > 0) {
            b.setText(String.valueOf(vecinas[f][c]));
            b.setForeground(COLOR_NUMERO[vecinas[f][c]]);
        } else {
            for (int df = -1; df <= 1; df++)
                for (int dc = -1; dc <= 1; dc++)
                    abrir(f + df, c + dc);
        }
    }

    private void alternarBandera(int f, int c) {
        if (terminado || abierta[f][c]) return;
        bandera[f][c] = !bandera[f][c];
        banderas += bandera[f][c] ? 1 : -1;
        botones[f][c].setText(bandera[f][c] ? "F" : "");
        botones[f][c].setForeground(new Color(198, 40, 40));
        actualizarInfo("");
    }

    private void perder(int fPulsada, int cPulsada) {
        terminado = true;
        reloj.stop();
        for (int f = 0; f < FILAS; f++)
            for (int c = 0; c < COLUMNAS; c++)
                if (mina[f][c]) {
                    botones[f][c].setText("X");
                    botones[f][c].setForeground(Color.BLACK);
                    botones[f][c].setBackground(f == fPulsada && c == cPulsada
                            ? new Color(239, 83, 80) : new Color(255, 204, 128));
                }
        actualizarInfo("  ¡BOOM! Has perdido");
    }

    private void ganar() {
        terminado = true;
        reloj.stop();
        for (int f = 0; f < FILAS; f++)
            for (int c = 0; c < COLUMNAS; c++)
                if (mina[f][c]) {
                    botones[f][c].setText("F");
                    botones[f][c].setForeground(new Color(198, 40, 40));
                }
        banderas = MINAS;
        actualizarInfo("  ¡HAS GANADO!");
    }

    private void actualizarInfo(String extra) {
        info.setText("Minas: " + (MINAS - banderas) + "   Tiempo: " + segundos + " s" + extra);
    }
}

