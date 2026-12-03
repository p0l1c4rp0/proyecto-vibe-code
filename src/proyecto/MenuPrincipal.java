package proyecto;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

/**
 * Ventana principal. Muestra el menú con 4 botones y, al pulsar uno,
 * cambia el contenido de la ventana por el juego elegido.
 */
public class MenuPrincipal extends JFrame {

    private final JPanel panelMenu;
    private JuegoBase juegoActual;

    public MenuPrincipal() {
        super("Arcade Java");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        panelMenu = crearPanelMenu();
        setContentPane(panelMenu);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelMenu() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(200, 200, 200, 200));
        panel.setBackground(new Color(30, 30, 46));

        JLabel titulo = new JLabel("ARCADE JAVA - 2 JUGADORES", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        titulo.setForeground(Color.WHITE);
        panel.add(titulo, BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new GridLayout(2, 2, 15, 15));
        rejilla.setOpaque(false);
        rejilla.add(crearBoton("Tanques", "WASD+F contra flechas+L", TanquesPanel::new, new Color(66, 133, 244)));
        rejilla.add(crearBoton("Snake Duelo", "WASD contra flechas", SnakePanel::new, new Color(76, 175, 80)));
        rejilla.add(crearBoton("Conecta Panel", "Por turnos con el ratón", Conecta4Panel::new, new Color(229, 91, 91)));
        rejilla.add(crearBoton("Memory", "Parejas por turnos", MemoryPanel::new, new Color(255, 167, 38)));
        panel.add(rejilla, BorderLayout.CENTER);
        return panel;
    }

    /** Crea un botón del menú. Recibe una "fábrica" para crear el juego solo cuando se pulsa. */
    private JButton crearBoton(String nombre, String descripcion, Supplier<JuegoBase> fabrica, Color color) {
        JButton boton = new JButton("<html><div style='text-align:center'><b style='font-size:20px'>"
                + nombre + "</b><br>" + descripcion + "</div></html>");
        boton.setPreferredSize(new Dimension(250, 120));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.addActionListener(e -> mostrarJuego(fabrica.get()));                                                                                          
        return boton;
    }

    private void mostrarJuego(JuegoBase juego) {
        juegoActual = juego;

        // Barra superior con el botón para volver
        JButton volver = new JButton("\u2190 Volver al menú");
        volver.setFocusable(false); // así no le quita el teclado al juego
        volver.addActionListener(e -> volverAlMenu());
        JLabel nombre = new JLabel(juego.getNombre(), SwingConstants.CENTER);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 16));
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        barra.add(volver, BorderLayout.WEST);
        barra.add(nombre, BorderLayout.CENTER);
        barra.add(Box.createHorizontalStrut(volver.getPreferredSize().width), BorderLayout.EAST);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(barra, BorderLayout.NORTH);
        contenedor.add(juego, BorderLayout.CENTER);

        setContentPane(contenedor);
        pack();
        setLocationRelativeTo(null);
        revalidate();
        juego.iniciar();
        SwingUtilities.invokeLater(juego::requestFocusInWindow);
    }

    private void volverAlMenu() {
        if (juegoActual != null) {
            juegoActual.detener();
            juegoActual = null;
        }
        setContentPane(panelMenu);
        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }
}