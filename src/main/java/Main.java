import appcontext.AppContext;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * MAIN - titik masuk aplikasi Yeyodra.
 * Membuat AppContext (yang merakit semua layer) lalu menampilkan jendela.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new AppContext().start());
    }
}
