package com.carcassonne.ui;

import com.carcassonne.model.UserRole;
import com.carcassonne.model.User;
import com.carcassonne.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class RoleSelectionScreen extends JFrame {
    
    // Couleurs du theme
    private static final Color PRIMARY_COLOR = new Color(139, 69, 19);
    private static final Color SECONDARY_COLOR = new Color(34, 139, 34);
    private static final Color BACKGROUND_COLOR = new Color(245, 235, 220);
    private static final Color TEXT_COLOR = new Color(50, 30, 10);
    private static final Color CARD_COLOR = new Color(255, 250, 240);
    private static final Color HOVER_COLOR = new Color(255, 245, 230);
    
    public RoleSelectionScreen() {
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Carcassonne - Selection du Role");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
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
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Panel des cartes de roles
        JPanel cardsPanel = new JPanel(new GridBagLayout());
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 50, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.NONE;
        
        // Carte Joueur
        gbc.gridx = 0;
        cardsPanel.add(createRoleCard(UserRole.JOUEUR, "Joueur", 
            "Participez aux parties", 
            "Creez votre compte et affrontez d'autres joueurs dans des parties passionnantes de Carcassonne.",
            new Color(46, 125, 50)), gbc);
        
        // Carte Spectateur
        gbc.gridx = 1;
        cardsPanel.add(createRoleCard(UserRole.SPECTATEUR, "Spectateur", 
            "Observez les parties",
            "Rejoignez en tant que spectateur pour observer les parties en cours sans participer.",
            new Color(25, 118, 210)), gbc);
        
        // Carte Arbitre
        gbc.gridx = 2;
        cardsPanel.add(createRoleCard(UserRole.ARBITRE, "Arbitre", 
            "Gerez les parties",
            "Supervisez les parties, gerez les conflits et assurez le bon deroulement du jeu.",
            new Color(198, 40, 40)), gbc);
        
        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        
        // Footer
        JLabel footerLabel = new JLabel("Selectionnez votre role pour continuer");
        footerLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        footerLabel.setForeground(new Color(120, 100, 80));
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        mainPanel.add(footerLabel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
        setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("CARCASSONNE");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 42));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Choisissez votre role");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitleLabel.setForeground(TEXT_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(10));
        header.add(subtitleLabel);
        
        return header;
    }
    
    private JPanel createRoleCard(UserRole role, String title, String subtitle, String description, Color accentColor) {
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
                        onRoleSelected(role);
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
                    g2d.setColor(new Color(0, 0, 0, 30));
                    g2d.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 20, 20);
                }
                
                // Fond de la carte
                g2d.setColor(hovered ? HOVER_COLOR : CARD_COLOR);
                g2d.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 20, 20);
                
                // Bordure
                g2d.setColor(hovered ? accentColor : new Color(200, 180, 150));
                g2d.setStroke(new BasicStroke(hovered ? 3 : 2));
                g2d.drawRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 20, 20);
                
                // Bande de couleur en haut
                g2d.setColor(accentColor);
                g2d.fillRoundRect(0, 0, getWidth() - 5, 8, 20, 20);
                g2d.fillRect(0, 4, getWidth() - 5, 8);
            }
        };
        
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(240, 320));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        
        // Icone
        JPanel iconPanel = createRoleIcon(role, accentColor);
        iconPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Titre
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(accentColor);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Description
        JTextArea descArea = new JTextArea(description);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descArea.setForeground(new Color(100, 80, 60));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        descArea.setMaximumSize(new Dimension(200, 80));
        
        card.add(iconPanel);
        card.add(Box.createVerticalStrut(20));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(descArea);
        
        return card;
    }
    
    private JPanel createRoleIcon(UserRole role, Color color) {
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = 60;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                // Cercle de fond
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2d.fillOval(x, y, size, size);
                
                g2d.setColor(color);
                g2d.setStroke(new BasicStroke(3));
                
                switch (role) {
                    case JOUEUR:
                        // Icone meeple
                        int[] xPoints = {x+30, x+20, x+15, x+15, x+25, x+35, x+45, x+45, x+40};
                        int[] yPoints = {y+10, y+20, y+25, y+50, y+50, y+35, y+50, y+25, y+20};
                        g2d.fillPolygon(xPoints, yPoints, 9);
                        g2d.fillOval(x+22, y+5, 16, 16);
                        break;
                    case SPECTATEUR:
                        // Icone oeil
                        g2d.drawOval(x+15, y+20, 30, 20);
                        g2d.fillOval(x+25, y+25, 10, 10);
                        break;
                    case ARBITRE:
                        // Icone balance/marteau
                        g2d.setStroke(new BasicStroke(4));
                        g2d.drawLine(x+30, y+15, x+30, y+45);
                        g2d.drawLine(x+15, y+25, x+45, y+25);
                        g2d.fillRect(x+20, y+42, 20, 8);
                        break;
                }
            }
            
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(80, 80);
            }
        };
        iconPanel.setOpaque(false);
        return iconPanel;
    }
    
    private void onRoleSelected(UserRole role) {
        if (role == UserRole.SPECTATEUR) {
            // Connexion automatique pour spectateur
            User user = AuthService.loginSpectateur();
            if (user != null) {
                dispose();
                new DashboardScreen(user);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la creation du compte spectateur.\nVerifiez la connexion a la base de donnees.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Ouvrir l'ecran de login pour joueur ou arbitre
            dispose();
            new LoginScreen(role);
        }
    }
}
