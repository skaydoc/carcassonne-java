import java.sql.*;

/**
 * Gestion des spectateurs temporaires.
 * Les spectateurs sont créés à l'entrée et supprimés à la déconnexion.
 */
public class SpectatorService {

    /**
     * Crée un spectateur temporaire dans la base de données.
     * 
     * @param pseudo Le pseudo du spectateur
     * @return L'ID du spectateur créé, ou -1 en cas d'erreur
     */
    public static int createTemporarySpectator(String pseudo) {
        String sql = "INSERT INTO spectateurs (pseudo) VALUES (?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, pseudo);
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            int id = -1;
            if (keys.next()) {
                id = keys.getInt(1);
            }
            keys.close();
            stmt.close();

            System.out.println("[Spectateur] Créé : " + pseudo + " (id=" + id + ")");
            return id;

        } catch (SQLException e) {
            // Si le pseudo existe déjà, essayer avec un suffixe
            if (e.getMessage().contains("Duplicate")) {
                return createTemporarySpectator(pseudo + "_" + System.currentTimeMillis() % 1000);
            }
            System.err.println("[Spectateur] Erreur création : " + e.getMessage());
            return -1;
        }
    }

    /**
     * Supprime un spectateur de la base de données (à la déconnexion).
     * 
     * @param spectatorId L'ID du spectateur à supprimer
     */
    public static void deleteSpectator(int spectatorId) {
        if (spectatorId <= 0)
            return;

        String sql = "DELETE FROM spectateurs WHERE id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, spectatorId);
            int rows = stmt.executeUpdate();
            stmt.close();

            if (rows > 0) {
                System.out.println("[Spectateur] Supprimé (id=" + spectatorId + ")");
            }
        } catch (SQLException e) {
            System.err.println("[Spectateur] Erreur suppression : " + e.getMessage());
        }
    }

    /**
     * Supprime tous les spectateurs (nettoyage au démarrage de l'app).
     */
    public static void cleanupAllSpectators() {
        String sql = "DELETE FROM spectateurs";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            int rows = stmt.executeUpdate(sql);
            stmt.close();

            if (rows > 0) {
                System.out.println("[Spectateur] Nettoyage : " + rows + " spectateur(s) supprimé(s)");
            }
        } catch (SQLException e) {
            System.err.println("[Spectateur] Erreur nettoyage : " + e.getMessage());
        }
    }
}
