package proyecto;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Todo lo de Swing debe ejecutarse en el hilo de eventos (EDT).
        SwingUtilities.invokeLater(() -> {
            try {
                // Look and Feel multiplataforma: respeta los colores en Windows, Mac y Linux.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignorada) { }
            new MenuPrincipal().setVisible(true);
        });
    }
}