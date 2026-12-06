package com.carcassonne.ui;

import com.carcassonne.model.User;
import com.carcassonne.model.UserRole;
import com.carcassonne.service.AuthService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginScreen extends JFrame {
    
    private UserRole selectedRole;
    private JTextField pseudoField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel messageLabel;
    
    // Couleurs
    private static final Color PRIMARY_COLOR = new Color(139, 69, 19);
    private static final Color SECONDARY_COLOR = new Color(34, 139, 34);
    private static final Color BACKGROUND_COLOR = new Color(245, 235, 220);
    private static final Color TEXT_COLOR = new Color(50, 30, 10);
    private static final Color ERROR_COLOR = new Color(198, 40, 40);
    private static final Color SUCCESS_COLOR = new Color(46, 125, 50);
    
    public LoginScreen(UserRole role) {
        this.selectedRole = role;
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Carcassonne - Connexion " + selectedRole.getDisplayName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 550);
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
        
        // Header avec bouton retour
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Formulaire de connexion
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        setVisible(true);
        
        // Focus sur le champ pseudo
        pseudoField.requestFocusInWindow();
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        // Bouton retour
        JButton backButton = new JButton("< Retour");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        backButton.setForeground(PRIMARY_COLOR);
        backButton.setContentAreaFilled(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            dispose();
            new RoleSelectionScreen();
        });
        backButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                backButton.setForeground(SECONDARY_COLOR);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                backButton.setForeground(PRIMARY_COLOR);
            }
        });
        
        header.add(backButton, BorderLayout.WEST);
        
        // Titre central
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        
        JLabel titleLabel = new JLabel("CARCASSONNE");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 32));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        header.add(titlePanel, BorderLayout.CENTER);
        
        // Placeholder pour equilibrer
        JLabel placeholder = new JLabel("        ");
        header.add(placeholder, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createFormPanel() {
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setOpaque(false);
        
        // Carte du formulaire
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre
                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 25, 25);
                
                // Fond
                g2d.setColor(new Color(255, 250, 240));
                g2d.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 25, 25);
                
                // Bordure
                g2d.setColor(new Color(200, 180, 150));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 25, 25);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 400));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Icone et titre du role
        Color roleColor = selectedRole == UserRole.JOUEUR ? SECONDARY_COLOR : ERROR_COLOR;
        
        JLabel roleLabel = new JLabel("Connexion " + selectedRole.getDisplayName());
        roleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        roleLabel.setForeground(roleColor);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel roleDescLabel = new JLabel(selectedRole.getDescription());
        roleDescLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
        roleDescLabel.setForeground(new Color(120, 100, 80));
        roleDescLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Champ Pseudo
        JLabel pseudoLabel = new JLabel("Pseudo");
        pseudoLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        pseudoLabel.setForeground(TEXT_COLOR);
        pseudoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        pseudoField = new JTextField();
        pseudoField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        pseudoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pseudoField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 160, 140), 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Champ Mot de passe
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        passwordLabel.setForeground(TEXT_COLOR);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 160, 140), 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Enter key listener
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        
        // Message d'erreur/succes
        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        
        loginButton = createStyledButton("Connexion", roleColor);
        loginButton.addActionListener(e -> performLogin());
        
        registerButton = createStyledButton("Inscription", new Color(100, 100, 100));
        registerButton.addActionListener(e -> performRegister());
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        // Assemblage
        card.add(roleLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(roleDescLabel);
        card.add(Box.createVerticalStrut(30));
        card.add(pseudoLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(pseudoField);
        card.add(Box.createVerticalStrut(20));
        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(15));
        card.add(messageLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(buttonPanel);
        
        formContainer.add(card);
        return formContainer;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(bgColor.brighter());
                } else {
                    g2d.setColor(bgColor);
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(130, 45));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private void performLogin() {
        String pseudo = pseudoField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (pseudo.isEmpty() || password.isEmpty()) {
            showMessage("Veuillez remplir tous les champs", ERROR_COLOR);
            return;
        }
        
        User user;
        if (selectedRole == UserRole.JOUEUR) {
            user = AuthService.loginJoueur(pseudo, password);
        } else if (selectedRole == UserRole.ARBITRE) {
            user = AuthService.loginArbitre(pseudo, password);
        } else {
            user = null;
        }

        if (user != null) {
            showMessage("Connexion reussie!", SUCCESS_COLOR);
            Timer timer = new Timer(500, e -> {
                dispose();
                new DashboardScreen(user);
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            showMessage("Pseudo ou mot de passe incorrect", ERROR_COLOR);
            passwordField.setText("");
        }
    }
    
    private void performRegister() {
        String pseudo = pseudoField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (pseudo.isEmpty() || password.isEmpty()) {
            showMessage("Veuillez remplir tous les champs", ERROR_COLOR);
            return;
        }
        
        if (pseudo.length() < 3) {
            showMessage("Le pseudo doit avoir au moins 3 caracteres", ERROR_COLOR);
            return;
        }
        
        if (password.length() < 4) {
            showMessage("Le mot de passe doit avoir au moins 4 caracteres", ERROR_COLOR);
            return;
        }
        
        boolean success = false;
        if (selectedRole == UserRole.JOUEUR) {
            success = AuthService.registerJoueur(pseudo, password);
        } else if (selectedRole == UserRole.ARBITRE) {
            success = AuthService.registerArbitre(pseudo, password);
        }
        
        if (success) {
            showMessage("Inscription reussie! Vous pouvez vous connecter.", SUCCESS_COLOR);
        } else {
            showMessage("Ce pseudo existe deja", ERROR_COLOR);
        }
    }
    
    private void showMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setForeground(color);
    }
}
