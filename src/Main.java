import vista.MenuCapitaLend;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuCapitaLend ventana = new MenuCapitaLend();
            ventana.setVisible(true);
        });
    }
}
