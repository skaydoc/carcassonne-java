package com.carcassonne.service;

import com.carcassonne.database.DatabaseConnection;
import com.carcassonne.model.User;
import com.carcassonne.model.UserRole;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.UUID;

public class AuthService {
    
    // Hash le mot de passe avec SHA-256
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur de hashage", e);
        }
    }
    
    // ==================== JOUEUR ====================
    
    public static User loginJoueur(String pseudo, String password) {
        String sql = "SELECT * FROM joueurs WHERE pseudo = ? AND password_hash = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pseudo);
            stmt.setString(2, hashPassword(password));
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                // Mettre a jour last_login
                updateLastLogin("joueurs", rs.getInt("id"));
                return new User(
                    rs.getInt("id"),
                    rs.getString("pseudo"),
                    UserRole.JOUEUR
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static boolean registerJoueur(String pseudo, String password) {
        if (pseudoExists("joueurs", pseudo)) {
            return false;
        }
        
        String sql = "INSERT INTO joueurs (pseudo, password_hash) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pseudo);
            stmt.setString(2, hashPassword(password));
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ==================== SPECTATEUR ====================
    
    public static User loginSpectateur() {
        String uniquePseudo = generateUniqueSpectatorPseudo();
        
        String sql = "INSERT INTO spectateurs (pseudo) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, uniquePseudo);
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return new User(rs.getInt(1), uniquePseudo, UserRole.SPECTATEUR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private static String generateUniqueSpectatorPseudo() {
        String pseudo;
        int attempts = 0;
        do {
            String uuid = UUID.randomUUID().toString().substring(0, 8);
            pseudo = "Spectateur_" + uuid;
            attempts++;
        } while (pseudoExists("spectateurs", pseudo) && attempts < 100);
        
        return pseudo;
    }
    
    // ==================== ARBITRE ====================
    
    public static User loginArbitre(String pseudo, String password) {
        String sql = "SELECT * FROM arbitres WHERE pseudo = ? AND password_hash = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pseudo);
            stmt.setString(2, hashPassword(password));
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                updateLastLogin("arbitres", rs.getInt("id"));
                return new User(
                    rs.getInt("id"),
                    rs.getString("pseudo"),
                    UserRole.ARBITRE
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static boolean registerArbitre(String pseudo, String password) {
        if (pseudoExists("arbitres", pseudo)) {
            return false;
        }
        
        String sql = "INSERT INTO arbitres (pseudo, password_hash) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pseudo);
            stmt.setString(2, hashPassword(password));
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ==================== UTILITAIRES ====================
    
    private static boolean pseudoExists(String table, String pseudo) {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE pseudo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, pseudo);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private static void updateLastLogin(String table, int userId) {
        String sql = "UPDATE " + table + " SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
