package proyecto;

import javax.swing.JPanel;

/**
 * Clase base que comparten los 4 juegos.
 * Obliga a que todos tengan el mismo "contrato" para que el menú
 * pueda arrancarlos y pararlos sin saber de qué juego se trata.
 */
public abstract class JuegoBase extends JPanel {

    /** Nombre que se muestra en la barra superior. */
    public abstract String getNombre();

    /** Se llama cuando el juego pasa a ser visible: empieza la partida. */
    public abstract void iniciar();

    /** Se llama al volver al menú: hay que parar timers para no gastar CPU. */
    public abstract void detener();
}
