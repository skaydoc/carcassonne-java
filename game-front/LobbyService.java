import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de lobby multijoueur via la base de données.
 * Permet de créer, lister, rejoindre des parties et d'échanger des coups.
 */
public class LobbyService {

    // === Info d'une partie en attente ===
    public static class WaitingGame {
        public final int partieId;
        public final String joueur1Pseudo;
        public final long seed;

        public WaitingGame(int partieId, String joueur1Pseudo, long seed) {
            this.partieId = partieId;
            this.joueur1Pseudo = joueur1Pseudo;
            this.seed = seed;
        }
    }

    // === Représentation d'un coup ===
    public static class Coup {
        public final int id;
        public final String joueurPseudo;
        public final String typeCoup;
        public final String tileDesc;
        public final int posX;
        public final int posY;
        public final String meepleDirection;
        public final String meepleType;
        public final int rotation;

        public Coup(int id, String joueurPseudo, String typeCoup, String tileDesc,
                    int posX, int posY, String meepleDirection, String meepleType, int rotation) {
            this.id = id;
            this.joueurPseudo = joueurPseudo;
            this.typeCoup = typeCoup;
            this.tileDesc = tileDesc;
            this.posX = posX;
            this.posY = posY;
            this.meepleDirection = meepleDirection;
            this.meepleType = meepleType;
            this.rotation = rotation;
        }
    }

    /**
     * Crée une nouvelle partie en attente d'un deuxième joueur.
     * @return l'ID de la partie créée, ou -1 en cas d'erreur
     */
    public static int createGame(int joueur1Id, long seed) {
        String sql = "INSERT INTO parties (joueur1_id, joueur2_id, statut, seed, type_arbitrage) " +
                     "VALUES (?, ?, 'en_attente', ?, 'auto')";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            // joueur2_id ne peut pas être NULL à cause de la contrainte NOT NULL,
            // on utilise joueur1_id temporairement et on le mettra à jour au join
            // En fait, joueur2_id est NOT NULL dans le schéma, on doit trouver un contournement
            // On va utiliser joueur1_id comme placeholder
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, joueur1Id);
            stmt.setInt(2, joueur1Id); // placeholder, sera remplacé au join
            stmt.setLong(3, seed);
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int partieId = keys.getInt(1);
                System.out.println("[Lobby] Partie #" + partieId + " créée (en attente)");
                return partieId;
            }
            keys.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur création partie: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Liste les parties en attente d'un deuxième joueur.
     */
    public static List<WaitingGame> getWaitingGames() {
        List<WaitingGame> games = new ArrayList<>();
        String sql = "SELECT p.id, j1.pseudo, p.seed FROM parties p " +
                     "JOIN joueurs j1 ON p.joueur1_id = j1.id " +
                     "WHERE p.statut = 'en_attente' " +
                     "ORDER BY p.created_at DESC";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                games.add(new WaitingGame(
                    rs.getInt("id"),
                    rs.getString("pseudo"),
                    rs.getLong("seed")
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur liste parties: " + e.getMessage());
        }
        return games;
    }

    /**
     * Rejoint une partie en attente.
     * @return true si la jonction a réussi
     */
    public static boolean joinGame(int partieId, int joueur2Id) {
        String sql = "UPDATE parties SET joueur2_id = ?, statut = 'en_cours' " +
                     "WHERE id = ? AND statut = 'en_attente'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, joueur2Id);
            stmt.setInt(2, partieId);
            int rows = stmt.executeUpdate();
            stmt.close();
            if (rows > 0) {
                System.out.println("[Lobby] Joueur " + joueur2Id + " a rejoint partie #" + partieId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur join partie: " + e.getMessage());
        }
        return false;
    }

    /**
     * Vérifie si une partie est passée en cours (le joueur 2 a rejoint).
     * @return le pseudo du joueur 2, ou null si toujours en attente
     */
    public static String checkGameStarted(int partieId) {
        String sql = "SELECT j2.pseudo FROM parties p " +
                     "JOIN joueurs j2 ON p.joueur2_id = j2.id " +
                     "WHERE p.id = ? AND p.statut = 'en_cours'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, partieId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String pseudo = rs.getString("pseudo");
                rs.close();
                stmt.close();
                return pseudo;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur check partie: " + e.getMessage());
        }
        return null;
    }

    /**
     * Récupère le seed d'une partie.
     */
    public static long getGameSeed(int partieId) {
        String sql = "SELECT seed FROM parties WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, partieId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                long seed = rs.getLong("seed");
                rs.close();
                stmt.close();
                return seed;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur get seed: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Enregistre un coup dans la base de données.
     */
    public static void recordMove(int partieId, String joueurPseudo, String typeCoup,
                                   String tileDesc, int posX, int posY,
                                   String meepleDirection, String meepleType, int rotation) {
        String sql = "INSERT INTO coups (partie_id, joueur_pseudo, type_coup, tile_desc, " +
                     "pos_x, pos_y, meeple_direction, meeple_type, rotation) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, partieId);
            stmt.setString(2, joueurPseudo);
            stmt.setString(3, typeCoup);
            stmt.setString(4, tileDesc);
            stmt.setInt(5, posX);
            stmt.setInt(6, posY);
            stmt.setString(7, meepleDirection);
            stmt.setString(8, meepleType);
            stmt.setInt(9, rotation);
            stmt.executeUpdate();
            stmt.close();
            System.out.println("[Lobby] Coup enregistré: " + typeCoup + " par " + joueurPseudo);
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur enregistrement coup: " + e.getMessage());
        }
    }

    /**
     * Récupère les coups après un ID donné (pour polling).
     */
    public static List<Coup> getMovesAfter(int partieId, int afterId) {
        List<Coup> coups = new ArrayList<>();
        String sql = "SELECT id, joueur_pseudo, type_coup, tile_desc, pos_x, pos_y, " +
                     "meeple_direction, meeple_type, rotation " +
                     "FROM coups WHERE partie_id = ? AND id > ? ORDER BY id ASC";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, partieId);
            stmt.setInt(2, afterId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                coups.add(new Coup(
                    rs.getInt("id"),
                    rs.getString("joueur_pseudo"),
                    rs.getString("type_coup"),
                    rs.getString("tile_desc"),
                    rs.getInt("pos_x"),
                    rs.getInt("pos_y"),
                    rs.getString("meeple_direction"),
                    rs.getString("meeple_type"),
                    rs.getInt("rotation")
                ));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur fetch coups: " + e.getMessage());
        }
        return coups;
    }

    /**
     * Supprime une partie en attente (si le créateur annule).
     */
    public static void cancelGame(int partieId) {
        String sql = "DELETE FROM parties WHERE id = ? AND statut = 'en_attente'";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, partieId);
            stmt.executeUpdate();
            stmt.close();
            System.out.println("[Lobby] Partie #" + partieId + " annulée");
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur annulation: " + e.getMessage());
        }
    }

    /**
     * Met à jour les scores et le statut d'une partie terminée.
     */
    public static void finishGame(int partieId, int score1, int score2) {
        String sql = "UPDATE parties SET score_joueur1 = ?, score_joueur2 = ?, statut = 'terminee' WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, score1);
            stmt.setInt(2, score2);
            stmt.setInt(3, partieId);
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Lobby] Erreur fin de partie: " + e.getMessage());
        }
    }
}
