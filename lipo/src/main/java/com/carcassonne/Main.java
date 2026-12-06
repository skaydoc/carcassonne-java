package com.carcassonne;

import com.carcassonne.ui.SplashScreen;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Utiliser le look and feel du systeme
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Lancer l'application sur l'EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            new SplashScreen();
        });
    }
}
