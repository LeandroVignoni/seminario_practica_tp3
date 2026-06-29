// Vignoni Leandro DNI 39651446

import vista.MenuCapitaLend;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicacion.
 *
 * Razonamiento de diseño:
 * - Su unica responsabilidad es arrancar la interfaz; no contiene logica de
 *   negocio. Mantenerlo minimo refuerza la separacion de capas (MVC).
 * - Se usa SwingUtilities.invokeLater porque Swing no es thread-safe: toda la
 *   construccion y manipulacion de componentes debe ocurrir en el Event Dispatch
 *   Thread (EDT). Asi se evitan condiciones de carrera en la UI.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuCapitaLend ventana = new MenuCapitaLend();
            ventana.setVisible(true);
        });
    }
}
