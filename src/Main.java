import controller.FireController;

/**
 * Clase principal que inicia la aplicación Fuego.
 */
public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new FireController().start();
        });
    }
}
