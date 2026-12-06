import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton de connexion à la base de données MySQL.
 */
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

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        // Constructeur privé (singleton)
    }

    /**
     * Retourne l'instance unique de DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Retourne une connexion active à la base de données.
     * Crée une nouvelle connexion si nécessaire.
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Charger le driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, requiredSetting("DB_USER"), requiredSetting("DB_PASSWORD"));
                System.out.println("[DB] Connexion à MySQL établie avec succès.");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                        "Driver MySQL introuvable. Vérifiez que mysql-connector-j est dans le classpath.", e);
            }
        }
        return connection;
    }

    /**
     * Ferme la connexion à la base de données.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connexion MySQL fermée.");
            } catch (SQLException e) {
                System.err.println("[DB] Erreur lors de la fermeture : " + e.getMessage());
            }
        }
    }

    /**
     * Teste la connexion à la base de données.
     * 
     * @return true si la connexion est fonctionnelle
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DB] Test de connexion échoué : " + e.getMessage());
            return false;
        }
    }
}
