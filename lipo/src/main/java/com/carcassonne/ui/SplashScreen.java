package com.carcassonne.ui;

import com.carcassonne.database.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class SplashScreen extends JWindow {
    
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private int progress = 0;
    
    // Couleurs du theme
    private static final Color PRIMARY_COLOR = new Color(139, 69, 19);      // Marron medieval
    private static final Color SECONDARY_COLOR = new Color(34, 139, 34);    // Vert foret
    private static final Color BACKGROUND_COLOR = new Color(245, 235, 220); // Beige parchemin
    private static final Color TEXT_COLOR = new Color(50, 30, 10);          // Marron fonce
    
    public SplashScreen() {
        initComponents();
        startLoading();
    }
    
    private void initComponents() {
        setSize(500, 350);
        setLocationRelativeTo(null);
        
        // Fenetre arrondie
        setShape(new RoundRectangle2D.Double(0, 0, 500, 350, 30, 30));
        
        // Panel principal avec fond personnalise
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond degrade
                GradientPaint gradient = new GradientPaint(
                    0, 0, BACKGROUND_COLOR,
                    0, getHeight(), new Color(220, 200, 170)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Bordure
                g2d.setColor(PRIMARY_COLOR);
                g2d.setStroke(new BasicStroke(4));
                g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 28, 28);
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setOpaque(false);
        
        // Panel central
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        // Titre du jeu
        JLabel titleLabel = new JLabel("CARCASSONNE");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 48));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Le jeu de tuiles medieval");
        subtitleLabel.setFont(new Font("Serif", Font.ITALIC, 18));
        subtitleLabel.setForeground(TEXT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Icone decorative (tuile stylisee)
        JPanel iconPanel = createTileIcon();
        iconPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Barre de progression personnalisee
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(350, 25));
        progressBar.setMaximumSize(new Dimension(350, 25));
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("SansSerif", Font.BOLD, 12));
        progressBar.setForeground(SECONDARY_COLOR);
        progressBar.setBackground(new Color(200, 180, 150));
        progressBar.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Label de statut
        statusLabel = new JLabel("Initialisation...");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusLabel.setForeground(TEXT_COLOR);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Assemblage
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(subtitleLabel);
        centerPanel.add(Box.createVerticalStrut(30));
        centerPanel.add(iconPanel);
        centerPanel.add(Box.createVerticalStrut(30));
        centerPanel.add(progressBar);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(statusLabel);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Version en bas
        JLabel versionLabel = new JLabel("Version 1.0");
        versionLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        versionLabel.setForeground(new Color(120, 100, 80));
        versionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        versionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainPanel.add(versionLabel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
        setVisible(true);
    }
    
    private JPanel createTileIcon() {
        JPanel tilePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = 80;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                // Tuile de fond
                g2d.setColor(new Color(180, 160, 130));
                g2d.fillRoundRect(x, y, size, size, 10, 10);
                
                // Route
                g2d.setColor(new Color(139, 119, 101));
                g2d.fillRect(x + size/2 - 5, y, 10, size);
                g2d.fillRect(x, y + size/2 - 5, size, 10);
                
                // Chateau au centre
                g2d.setColor(PRIMARY_COLOR);
                g2d.fillRect(x + size/2 - 15, y + size/2 - 15, 30, 30);
                g2d.setColor(new Color(100, 50, 20));
                g2d.fillRect(x + size/2 - 5, y + size/2 - 20, 10, 10);
                
                // Bordure de la tuile
                g2d.setColor(PRIMARY_COLOR);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRoundRect(x, y, size, size, 10, 10);
            }
            
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(100, 100);
            }
        };
        tilePanel.setOpaque(false);
        return tilePanel;
    }
    
    private void startLoading() {
        Timer timer = new Timer(50, null);
        timer.addActionListener(e -> {
            progress += 2;
            progressBar.setValue(progress);
            
            // Mettre a jour le statut
            if (progress < 30) {
                statusLabel.setText("Chargement des ressources...");
            } else if (progress < 60) {
                statusLabel.setText("Connexion a la base de donnees...");
                if (progress == 30) {
                    // Initialiser la DB en arriere-plan
                    new Thread(() -> {
                        try {
                            DatabaseConnection.initializeDatabase();
                        } catch (Exception ex) {
                            System.err.println("Erreur DB: " + ex.getMessage());
                        }
                    }).start();
                }
            } else if (progress < 90) {
                statusLabel.setText("Preparation de l'interface...");
            } else {
                statusLabel.setText("Lancement...");
            }
            
            if (progress >= 100) {
                timer.stop();
                dispose();
                // Ouvrir l'ecran de selection de role
                SwingUtilities.invokeLater(() -> new RoleSelectionScreen());
            }
        });
        timer.start();
    }
}
