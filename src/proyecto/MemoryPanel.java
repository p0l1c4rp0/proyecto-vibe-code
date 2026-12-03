package proyecto;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Memory de 2 jugadores por turnos. Quien acierta una pareja suma un punto y repite turno;
 * si falla, pasa el turno al otro jugador. Gana quien tenga más parejas.
 */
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
    // El borde de una pareja encontrada indica quién la consiguió
    private static final Color BORDE_J1 = Color.BLACK, BORDE_J2 = Color.WHITE;

    private final JButton[] cartas = new JButton[FILAS * COLUMNAS];
    private final int[] valores = new int[FILAS * COLUMNAS];
    private final boolean[] encontrada = new boolean[FILAS * COLUMNAS];
    private final JLabel info = new JLabel("", SwingConstants.CENTER);
    private final Border bordeNormal = new JButton().getBorder();

    private final int[] puntos = new int[3]; // posiciones 1 y 2 (la 0 no se usa)
    private int turno = 1;
    private int primera = -1, segunda = -1;
    private int parejas;
    private boolean bloqueado; // true mientras se enseñan dos cartas distintas

    // Espera 0,8 s con las dos cartas a la vista, las tapa y cambia el turno
    private final Timer ocultar = new Timer(800, e -> {
        ponerOculta(primera);
        ponerOculta(segunda);
        primera = segunda = -1;
        turno = 3 - turno;
        bloqueado = false;
        actualizarInfo();
    });

    public MemoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(560, 500));
        ocultar.setRepeats(false);

        JButton nueva = new JButton("Nueva partida");
        nueva.setFocusable(false);
        nueva.addActionListener(e -> iniciar());
        info.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel arriba = new JPanel(new BorderLayout(10, 0));
        arriba.add(info, BorderLayout.CENTER);
        arriba.add(nueva, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);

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

        JLabel leyenda = new JLabel("Borde negro = pareja del Jugador 1   |   Borde blanco = pareja del Jugador 2",
                SwingConstants.CENTER);
        add(leyenda, BorderLayout.SOUTH);
    }

    @Override public String getNombre() { return "Memory - 2 jugadores"; }

    @Override
    public void iniciar() {
        ocultar.stop();
        List<Integer> lista = new ArrayList<>();
        for (int i = 0; i < PARES; i++) { lista.add(i); lista.add(i); }
        Collections.shuffle(lista);

        for (int i = 0; i < cartas.length; i++) {
            valores[i] = lista.get(i);
            encontrada[i] = false;
            cartas[i].setBorder(bordeNormal);
            ponerOculta(i);
        }
        primera = segunda = -1;
        puntos[1] = puntos[2] = 0;
        parejas = 0;
        turno = 1;
        bloqueado = false;
        actualizarInfo();
    }

    @Override public void detener() { ocultar.stop(); }

    private void clicEnCarta(int i) {
        if (bloqueado || encontrada[i] || i == primera) return;
        mostrar(i);

        if (primera == -1) {
            primera = i;
            return;
        }
        segunda = i;

        if (valores[primera] == valores[segunda]) {
            // ¡Pareja! Suma punto y el mismo jugador sigue jugando
            encontrada[primera] = encontrada[segunda] = true;
            Color borde = turno == 1 ? BORDE_J1 : BORDE_J2;
            cartas[primera].setBorder(BorderFactory.createLineBorder(borde, 4));
            cartas[segunda].setBorder(BorderFactory.createLineBorder(borde, 4));
            puntos[turno]++;
            parejas++;
            primera = segunda = -1;
        } else {
            bloqueado = true; // no se puede pulsar nada mientras se ven las dos cartas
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
        String marcador = "J1: " + puntos[1] + "   J2: " + puntos[2];
        if (parejas == PARES) {
            String resultado = puntos[1] == puntos[2] ? "¡Empate!"
                    : "¡Gana el Jugador " + (puntos[1] > puntos[2] ? 1 : 2) + "!";
            info.setText(resultado + "   (" + marcador + ")");
        } else {
            info.setText("Turno: Jugador " + turno + "   |   " + marcador);
        }
    }
}
