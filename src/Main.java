import com.aeroops.ui.MainFrame;
import com.aeroops.ui.Theme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.applyGlobalTheme();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
