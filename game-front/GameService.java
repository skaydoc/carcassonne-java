import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service pour récupérer les informations sur les parties (matchs).
 * Supporte 2 à 4 joueurs et les infos d'arbitrage.
 */
public class GameService {

    /**
     * Représente une partie avec les infos nécessaires pour l'affichage.
     * Supporte 2, 3, ou 4 joueurs + type d'arbitrage.
     */
    public static class GameInfo {
        public final int id;

        // Joueurs (2 obligatoires, 3e et 4e optionnels)
        public final String joueur1Pseudo;
        public final String joueur2Pseudo;
        public final String joueur3Pseudo; // null si absent
        public final String joueur4Pseudo; // null si absent

        // Scores
        public final int scoreJoueur1;
        public final int scoreJoueur2;
        public final int scoreJoueur3;
        public final int scoreJoueur4;

        // Arbitrage
        public final String typeArbitrage; // "auto" ou "manuel"
        public final String arbitrePseudo; // null si auto ou si pas encore assigné

        public final String statut;

        public GameInfo(int id,
                String joueur1Pseudo, String joueur2Pseudo,
                String joueur3Pseudo, String joueur4Pseudo,
                int scoreJoueur1, int scoreJoueur2,
                int scoreJoueur3, int scoreJoueur4,
                String typeArbitrage, String arbitrePseudo,
                String statut) {
            this.id = id;
            this.joueur1Pseudo = joueur1Pseudo;
            this.joueur2Pseudo = joueur2Pseudo;
            this.joueur3Pseudo = joueur3Pseudo;
            this.joueur4Pseudo = joueur4Pseudo;
            this.scoreJoueur1 = scoreJoueur1;
            this.scoreJoueur2 = scoreJoueur2;
            this.scoreJoueur3 = scoreJoueur3;
            this.scoreJoueur4 = scoreJoueur4;
            this.typeArbitrage = typeArbitrage;
            this.arbitrePseudo = arbitrePseudo;
            this.statut = statut;
        }

        /** Retourne le nombre de joueurs dans la partie (2, 3 ou 4) */
        public int getPlayerCount() {
            int count = 2;
            if (joueur3Pseudo != null)
                count++;
            if (joueur4Pseudo != null)
                count++;
            return count;
        }
    }

    /**
     * Récupère toutes les parties en cours avec tous les joueurs et l'arbitrage.
     */
    public static List<GameInfo> getActiveGames() {
        return fetchGames("WHERE p.statut = 'en_cours'");
    }

    /**
     * Récupère toutes les parties (tous statuts).
     */
    public static List<GameInfo> getAllGames() {
        return fetchGames("");
    }

    public static List<GameInfo> getRecentGamesForPlayer(int userId, int limit) {
        List<GameInfo> games = new ArrayList<>();

        String sql = "SELECT p.id, "
                + "j1.pseudo AS joueur1, j2.pseudo AS joueur2, "
                + "j3.pseudo AS joueur3, j4.pseudo AS joueur4, "
                + "p.score_joueur1, p.score_joueur2, "
                + "p.score_joueur3, p.score_joueur4, "
                + "p.type_arbitrage, a.pseudo AS arbitre_pseudo, "
                + "p.statut "
                + "FROM parties p "
                + "JOIN joueurs j1 ON p.joueur1_id = j1.id "
                + "JOIN joueurs j2 ON p.joueur2_id = j2.id "
                + "LEFT JOIN joueurs j3 ON p.joueur3_id = j3.id "
                + "LEFT JOIN joueurs j4 ON p.joueur4_id = j4.id "
                + "LEFT JOIN arbitres a ON p.arbitre_id = a.id "
                + "WHERE p.joueur1_id = ? OR p.joueur2_id = ? OR p.joueur3_id = ? OR p.joueur4_id = ? "
                + "ORDER BY p.created_at DESC "
                + "LIMIT ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            stmt.setInt(4, userId);
            stmt.setInt(5, limit);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                games.add(new GameInfo(
                        rs.getInt("id"),
                        rs.getString("joueur1"),
                        rs.getString("joueur2"),
                        rs.getString("joueur3"),
                        rs.getString("joueur4"),
                        rs.getInt("score_joueur1"),
                        rs.getInt("score_joueur2"),
                        rs.getInt("score_joueur3"),
                        rs.getInt("score_joueur4"),
                        rs.getString("type_arbitrage"),
                        rs.getString("arbitre_pseudo"),
                        rs.getString("statut")));
            }

            rs.close();
            stmt.close();

            System.out.println("[GameService] " + games.size() + " historique(s) trouve(s) pour joueur=" + userId);

        } catch (SQLException e) {
            System.err.println("[GameService] Erreur historique joueur : " + e.getMessage());
        }

        return games;
    }

    /**
     * Méthode privée commune pour récupérer les parties avec filtre.
     */
    private static List<GameInfo> fetchGames(String whereClause) {
        List<GameInfo> games = new ArrayList<>();

        String sql = "SELECT p.id, "
                + "j1.pseudo AS joueur1, j2.pseudo AS joueur2, "
                + "j3.pseudo AS joueur3, j4.pseudo AS joueur4, "
                + "p.score_joueur1, p.score_joueur2, "
                + "p.score_joueur3, p.score_joueur4, "
                + "p.type_arbitrage, a.pseudo AS arbitre_pseudo, "
                + "p.statut "
                + "FROM parties p "
                + "JOIN joueurs j1 ON p.joueur1_id = j1.id "
                + "JOIN joueurs j2 ON p.joueur2_id = j2.id "
                + "LEFT JOIN joueurs j3 ON p.joueur3_id = j3.id "
                + "LEFT JOIN joueurs j4 ON p.joueur4_id = j4.id "
                + "LEFT JOIN arbitres a ON p.arbitre_id = a.id "
                + whereClause + " "
                + "ORDER BY p.created_at DESC";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                games.add(new GameInfo(
                        rs.getInt("id"),
                        rs.getString("joueur1"),
                        rs.getString("joueur2"),
                        rs.getString("joueur3"), // null si absent
                        rs.getString("joueur4"), // null si absent
                        rs.getInt("score_joueur1"),
                        rs.getInt("score_joueur2"),
                        rs.getInt("score_joueur3"),
                        rs.getInt("score_joueur4"),
                        rs.getString("type_arbitrage"),
                        rs.getString("arbitre_pseudo"), // null si auto ou non assigné
                        rs.getString("statut")));
            }

            rs.close();
            stmt.close();

            System.out.println("[GameService] " + games.size() + " partie(s) trouvée(s).");

        } catch (SQLException e) {
            System.err.println("[GameService] Erreur : " + e.getMessage());
        }

        return games;
    }
}
