package com.carcassonne.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    
    private static final String URL = System.getenv().getOrDefault(
            "DB_URL", "jdbc:mysql://127.0.0.1:3306/carcassonne_db");

    private static String requiredSetting(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Variable d'environnement requise : " + name);
        }
        return value;
    }

    private static Connection connection = null;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, requiredSetting("DB_USER"), requiredSetting("DB_PASSWORD"));
                System.out.println("Connexion a la base de donnees reussie!");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL non trouve", e);
            }
        }
        return connection;
    }
    
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Table des joueurs
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS joueurs (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    pseudo VARCHAR(50) UNIQUE NOT NULL,
                    password_hash VARCHAR(256) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    last_login TIMESTAMP NULL,
                    parties_jouees INT DEFAULT 0,
                    parties_gagnees INT DEFAULT 0
                )
            """);
            
            // Table des spectateurs
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS spectateurs (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    pseudo VARCHAR(100) UNIQUE NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    last_activity TIMESTAMP NULL
                )
            """);
            
            // Table des arbitres
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS arbitres (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    pseudo VARCHAR(50) UNIQUE NOT NULL,
                    password_hash VARCHAR(256) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    last_login TIMESTAMP NULL,
                    parties_arbitrees INT DEFAULT 0
                )
            """);
            
            System.out.println("Tables initialisees avec succes!");
            
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'initialisation de la base: " + e.getMessage());
        }
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connexion fermee.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
