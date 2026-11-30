package proyecto;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Juego de memoria: 20 cartas (10 parejas). Se cuentan intentos y tiempo. */
public class MemoryPanel extends JuegoBase {

    private static final int FILAS = 4, COLUMNAS = 5, PARES = 10;
    private static final String[] SIMBOLOS = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};
    private static final Color[] COLORES = {
        new Color(229, 57, 53), new Color(251, 140, 0), new Color(253, 216, 53),
        new Color(67, 160, 71), new Color(0, 172, 193), new Color(30, 136, 229),
        new Color(94, 53, 177), new Color(216, 27, 96), new Color(109, 76, 65),
        new Color(84, 110, 122)
    };
    private static final Color COLOR_OCULTA = new Color(55, 71, 79);

    private final JButton[] cartas = new JButton[FILAS * COLUMNAS];
    private final int[] valores = new int[FILAS * COLUMNAS];
    private final boolean[] encontrada = new boolean[FILAS * COLUMNAS];
    private final JLabel info = new JLabel("", SwingConstants.CENTER);

    private int primera = -1, segunda = -1;
    private int intentos, parejas, segundos;
    private boolean bloqueado; // true mientras se muestran dos cartas distintas

    private final Timer reloj = new Timer(1000, e -> { segundos++; actualizarInfo(); });
    private final Timer ocultar = new Timer(800, e -> {
        ponerOculta(primera);
        ponerOculta(segunda);
        primera = segunda = -1;
        bloqueado = false;
    });

    public MemoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(560, 480));
        ocultar.setRepeats(false); // solo se dispara una vez cada vez que se arranca

        // Barra superior
        JButton nueva = new JButton("Nueva partida");
        nueva.setFocusable(false);
        nueva.addActionListener(e -> iniciar());
        info.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel arriba = new JPanel(new BorderLayout(10, 0));
        arriba.add(info, BorderLayout.CENTER);
        arriba.add(nueva, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);

        // Cuadrícula de cartas
        JPanel rejilla = new JPanel(new GridLayout(FILAS, COLUMNAS, 8, 8));
        for (int i = 0; i < cartas.length; i++) {
            final int indice = i;
            JButton b = new JButton();
            b.setFont(new Font("SansSerif", Font.BOLD, 36));
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
            b.setFocusPainted(false);
            b.addActionListener(e -> clicEnCarta(indice));
            cartas[i] = b;
            rejilla.add(b);
        }
        add(rejilla, BorderLayout.CENTER);
    }

    @Override public String getNombre() { return "Memory"; }

    @Override
    public void iniciar() {
        ocultar.stop();
        // Se crean las parejas (0,0,1,1,2,2...) y se barajan
        List<Integer> lista = new ArrayList<>();
        for (int i = 0; i < PARES; i++) { lista.add(i); lista.add(i); }
        Collections.shuffle(lista);

        for (int i = 0; i < cartas.length; i++) {
            valores[i] = lista.get(i);
            encontrada[i] = false;
            ponerOculta(i);
        }
        primera = segunda = -1;
        intentos = parejas = segundos = 0;
        bloqueado = false;
        actualizarInfo();
        reloj.restart();
    }

    @Override
    public void detener() {
        reloj.stop();
        ocultar.stop();
    }

    private void clicEnCarta(int i) {
        if (bloqueado || encontrada[i] || i == primera) return;
        mostrar(i);

        if (primera == -1) { // es la primera carta del intento
            primera = i;
            return;
        }
        segunda = i;
        intentos++;

        if (valores[primera] == valores[segunda]) { // ¡pareja!
            encontrada[primera] = encontrada[segunda] = true;
            parejas++;
            primera = segunda = -1;
            if (parejas == PARES) reloj.stop();
        } else { // no coinciden: se esperan 0,8 s y se vuelven a tapar
            bloqueado = true;
            ocultar.restart();
        }
        actualizarInfo();
    }

    private void mostrar(int i) {
        cartas[i].setText(SIMBOLOS[valores[i]]);
        cartas[i].setBackground(COLORES[valores[i]]);
    }

    private void ponerOculta(int i) {
        if (i < 0) return;
        cartas[i].setText("?");
        cartas[i].setBackground(COLOR_OCULTA);
    }

    private void actualizarInfo() {
        String estado = parejas == PARES ? "  ¡COMPLETADO!" : "";
        info.setText("Intentos: " + intentos + "   Parejas: " + parejas + "/" + PARES
                + "   Tiempo: " + segundos + " s" + estado);
    }
}
