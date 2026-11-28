package playmatch;

import playmatch.view.LoginFrame;

import javax.swing.*;

/** Point d'entrée de l'application graphique. */
public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");   // thème moderne si FlatLaf est présent
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
