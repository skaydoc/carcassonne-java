package com.carcassonne.ui;

import com.carcassonne.database.DatabaseConnection;
import com.carcassonne.model.User;
import com.carcassonne.model.UserRole;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class DashboardScreen extends JFrame {
    
    private User currentUser;
    
    // Couleurs
    private static final Color PRIMARY_COLOR = new Color(139, 69, 19);
    private static final Color SECONDARY_COLOR = new Color(34, 139, 34);
    private static final Color BACKGROUND_COLOR = new Color(245, 235, 220);
    private static final Color TEXT_COLOR = new Color(50, 30, 10);
    private static final Color CARD_COLOR = new Color(255, 250, 240);
    
    public DashboardScreen(User user) {
        this.currentUser = user;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Carcassonne - Tableau de bord");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // Panel principal
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, 0, BACKGROUND_COLOR,
                    0, getHeight(), new Color(230, 215, 195)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        // Header avec info utilisateur
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Contenu central
        JPanel contentPanel = createContentPanel();
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
        setVisible(true);
        
        // Fermeture propre de la connexion
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.closeConnection();
            }
        });
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Titre
        JLabel titleLabel = new JLabel("CARCASSONNE");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setForeground(PRIMARY_COLOR);
        
        // Panel utilisateur
        JPanel userPanel = new JPanel();
        userPanel.setOpaque(false);
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        
        // Badge du role
        Color roleColor = getRoleColor();
        JLabel roleLabel = new JLabel(currentUser.getRole().getDisplayName());
        roleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        roleLabel.setForeground(Color.WHITE);
        roleLabel.setOpaque(true);
        roleLabel.setBackground(roleColor);
        roleLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        roleLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        JLabel pseudoLabel = new JLabel(currentUser.getPseudo());
        pseudoLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        pseudoLabel.setForeground(TEXT_COLOR);
        pseudoLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        userPanel.add(roleLabel);
        userPanel.add(Box.createVerticalStrut(5));
        userPanel.add(pseudoLabel);
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);
        
        // Ligne de separation
        JPanel separator = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(180, 160, 140));
                g.fillRect(0, 0, getWidth(), 2);
            }
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(getWidth(), 2);
            }
        };
        separator.setOpaque(false);
        
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setOpaque(false);
        headerContainer.add(header, BorderLayout.CENTER);
        headerContainer.add(separator, BorderLayout.SOUTH);
        
        return headerContainer;
    }
    
    private JPanel createContentPanel() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        
        // Message de bienvenue
        JPanel welcomeCard = createCard(
            "Bienvenue, " + currentUser.getPseudo() + "!",
            getWelcomeMessage(),
            getRoleColor()
        );
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.3;
        content.add(welcomeCard, gbc);
        
        // Cartes d'action selon le role
        gbc.gridwidth = 1;
        gbc.weighty = 0.7;
        gbc.gridy = 1;
        
        switch (currentUser.getRole()) {
            case JOUEUR:
                gbc.gridx = 0;
                content.add(createActionCard("Nouvelle Partie", "Rejoindre ou creer une nouvelle partie", SECONDARY_COLOR, this::startNewGame), gbc);
                gbc.gridx = 1;
                content.add(createActionCard("Mes Statistiques", "Voir votre historique et vos performances", new Color(25, 118, 210), this::showStats), gbc);
                break;
            case SPECTATEUR:
                gbc.gridx = 0;
                content.add(createActionCard("Parties en cours", "Observer les parties actuellement jouees", new Color(25, 118, 210), this::watchGames), gbc);
                gbc.gridx = 1;
                content.add(createActionCard("Replays", "Revoir les parties terminees", new Color(156, 39, 176), this::showReplays), gbc);
                break;
            case ARBITRE:
                gbc.gridx = 0;
                content.add(createActionCard("Gerer les Parties", "Superviser et moderer les parties", new Color(198, 40, 40), this::manageGames), gbc);
                gbc.gridx = 1;
                content.add(createActionCard("Joueurs", "Voir la liste des joueurs", new Color(255, 152, 0), this::showPlayers), gbc);
                break;
        }
        
        return content;
    }
    
    private JPanel createCard(String title, String description, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(4, 4, getWidth() - 4, getHeight() - 4, 20, 20);
                
                // Fond
                g2d.setColor(CARD_COLOR);
                g2d.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 20, 20);
                
                // Bordure
                g2d.setColor(new Color(200, 180, 150));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 20, 20);
                
                // Bande de couleur
                g2d.setColor(accentColor);
                g2d.fillRect(0, 0, 6, getHeight() - 4);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 25));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea descArea = new JTextArea(description);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descArea.setForeground(new Color(100, 80, 60));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(descArea);
        
        return card;
    }
    
    private JPanel createActionCard(String title, String description, Color accentColor, Runnable action) {
        JPanel card = new JPanel() {
            private boolean hovered = false;
            
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        setCursor(new Cursor(Cursor.HAND_CURSOR));
                        repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        action.run();
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre
                if (hovered) {
                    g2d.setColor(new Color(0, 0, 0, 25));
                    g2d.fillRoundRect(6, 6, getWidth() - 6, getHeight() - 6, 20, 20);
                }
                
                // Fond
                g2d.setColor(hovered ? new Color(255, 252, 248) : CARD_COLOR);
                g2d.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);
                
                // Bordure
                g2d.setColor(hovered ? accentColor : new Color(200, 180, 150));
                g2d.setStroke(new BasicStroke(hovered ? 3 : 2));
                g2d.drawRoundRect(0, 0, getWidth() - 7, getHeight() - 7, 20, 20);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 25));
        
        // Icone coloree
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 40));
                g2d.fillOval(0, 0, 50, 50);
                g2d.setColor(accentColor);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawOval(5, 5, 40, 40);
            }
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(50, 50);
            }
            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descLabel.setForeground(new Color(120, 100, 80));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        card.add(iconPanel);
        card.add(Box.createVerticalStrut(20));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(descLabel);
        
        return card;
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(15, 30, 20, 30));
        
        // Bouton deconnexion
        JButton logoutButton = new JButton("Deconnexion");
        logoutButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        logoutButton.setForeground(new Color(150, 100, 80));
        logoutButton.setContentAreaFilled(false);
        logoutButton.setBorder(BorderFactory.createLineBorder(new Color(180, 160, 140), 1));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> {
            dispose();
            new RoleSelectionScreen();
        });
        
        footer.add(logoutButton, BorderLayout.EAST);
        
        return footer;
    }
    
    private Color getRoleColor() {
        return switch (currentUser.getRole()) {
            case JOUEUR -> SECONDARY_COLOR;
            case SPECTATEUR -> new Color(25, 118, 210);
            case ARBITRE -> new Color(198, 40, 40);
        };
    }
    
    private String getWelcomeMessage() {
        return switch (currentUser.getRole()) {
            case JOUEUR -> "Vous etes connecte en tant que joueur. Creez ou rejoignez une partie pour commencer a jouer!";
            case SPECTATEUR -> "Vous observez en tant que spectateur. Vous pouvez regarder les parties en cours sans y participer.";
            case ARBITRE -> "Vous etes connecte en tant qu'arbitre. Vous pouvez gerer et superviser les parties en cours.";
        };
    }
    
    // Actions placeholders
    private void startNewGame() {
        JOptionPane.showMessageDialog(this, "Fonctionnalite 'Nouvelle Partie' a implementer", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showStats() {
        JOptionPane.showMessageDialog(this, "Fonctionnalite 'Statistiques' a implementer", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void watchGames() {
        JOptionPane.showMessageDialog(this, "Fonctionnalite 'Observer les parties' a implementer", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showReplays() {
        JOptionPane.showMessageDialog(this, "Fonctionnalite 'Replays' a implementer", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void manageGames() {
        JOptionPane.showMessageDialog(this, "Fonctionnalite 'Gerer les parties' a implementer", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showPlayers() {
        JOptionPane.showMessageDialog(this, "Fonctionnalite 'Liste des joueurs' a implementer", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
