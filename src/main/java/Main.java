import appcontext.AppContext;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;

/**
 * MAIN - titik masuk aplikasi Yeyodra.
 * Mengaktifkan tema gelap FlatDarkLaf (Obsidian Slate & Emerald),
 * membuat AppContext, lalu menampilkan jendela utama.
 */
public class Main {

    public static void main(String[] args) {
        try {
            FlatDarkLaf.setup();
            UIManager.put("Panel.background", new Color(15, 18, 22));
            UIManager.put("Component.arc", 8);
            UIManager.put("Button.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Component.focusColor", new Color(34, 197, 139));
            UIManager.put("Component.borderColor", new Color(59, 72, 92));
            UIManager.put("TextField.background", new Color(20, 24, 31));
            UIManager.put("TextField.foreground", new Color(241, 245, 249));
            UIManager.put("TextArea.background", new Color(20, 24, 31));
            UIManager.put("TextArea.foreground", new Color(241, 245, 249));
            UIManager.put("ComboBox.background", new Color(35, 43, 54));
            UIManager.put("ComboBox.foreground", new Color(241, 245, 249));
            UIManager.put("Table.background", new Color(20, 24, 31));
            UIManager.put("Table.alternateRowColor", new Color(23, 28, 36));
            UIManager.put("Table.selectionBackground", new Color(21, 44, 38));
            UIManager.put("Table.selectionForeground", new Color(241, 245, 249));
            UIManager.put("Table.gridColor", new Color(40, 49, 62));
            UIManager.put("TableHeader.background", new Color(35, 43, 54));
            UIManager.put("TableHeader.foreground", new Color(168, 181, 199));
            UIManager.put("TableHeader.bottomSeparatorColor", new Color(59, 72, 92));
            UIManager.put("ScrollBar.track", new Color(20, 24, 31));
            UIManager.put("ScrollBar.thumb", new Color(44, 54, 69));
            UIManager.put("ScrollBar.width", 8);
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new AppContext().start());
    }
}
