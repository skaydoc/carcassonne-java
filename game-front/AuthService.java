import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * Service d'authentification pour Joueurs et Arbitres.
 * Gere le login, le register, et le hashing des mots de passe.
 * Connexion directe a MySQL via JDBC.
 */
public class AuthService {

    public static class PlayerProfile {
        private final int id;
        private final String pseudo;
        private final int partiesJouees;
        private final int partiesGagnees;
        private final int partiesPerdues;
        private final int scoreTotal;
        private final LocalDateTime lastLogin;

        public PlayerProfile(int id, String pseudo, int partiesJouees, int partiesGagnees, int partiesPerdues,
                int scoreTotal, LocalDateTime lastLogin) {
            this.id = id;
            this.pseudo = pseudo;
            this.partiesJouees = partiesJouees;
            this.partiesGagnees = partiesGagnees;
            this.partiesPerdues = partiesPerdues;
            this.scoreTotal = scoreTotal;
            this.lastLogin = lastLogin;
        }

        public int getId() {
            return id;
        }

        public String getPseudo() {
            return pseudo;
        }

        public int getPartiesJouees() {
            return partiesJouees;
        }

        public int getPartiesGagnees() {
            return partiesGagnees;
        }

        public int getPartiesPerdues() {
            return partiesPerdues;
        }

        public int getScoreTotal() {
            return scoreTotal;
        }

        public LocalDateTime getLastLogin() {
            return lastLogin;
        }
    }

    // ===================================================================
    // LOGIN
    // ===================================================================

    public static AuthResult login(String pseudo, String password, String role) {
        if (pseudo == null || pseudo.trim().isEmpty()) {
            return new AuthResult(false, "Le pseudo est requis.");
        }
        if (password == null || password.trim().isEmpty()) {
            return new AuthResult(false, "Le mot de passe est requis.");
        }

        String table = getTableForRole(role);
        if (table == null) {
            return new AuthResult(false, "Role invalide : " + role);
        }

        String sql = "SELECT id, pseudo, password_hash FROM " + table + " WHERE pseudo = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, pseudo.trim());

            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                rs.close();
                stmt.close();
                return new AuthResult(false, "Utilisateur introuvable.");
            }

            int userId = rs.getInt("id");
            String storedHash = rs.getString("password_hash");
            String userPseudo = rs.getString("pseudo");
            rs.close();
            stmt.close();

            String inputHash = hashPassword(password);
            if (!storedHash.equals(inputHash)) {
                return new AuthResult(false, "Mot de passe incorrect.");
            }

            updateLastLogin(conn, table, userId);

            System.out.println("[Auth] Connexion reussie pour " + userPseudo + " (" + role + ")");
            return new AuthResult(true, "Connexion reussie !", userId, userPseudo, role.toUpperCase());

        } catch (SQLException e) {
            System.err.println("[Auth] Erreur SQL lors du login : " + e.getMessage());
            return new AuthResult(false, "Erreur de connexion a la base de donnees : " + e.getMessage());
        }
    }

    // ===================================================================
    // REGISTER
    // ===================================================================

    public static AuthResult register(String pseudo, String password, String role) {
        if (pseudo == null || pseudo.trim().length() < 3) {
            return new AuthResult(false, "Le pseudo doit contenir au moins 3 caracteres.");
        }
        if (pseudo.trim().length() > 50) {
            return new AuthResult(false, "Le pseudo ne peut pas depasser 50 caracteres.");
        }
        if (password == null || password.length() < 6) {
            return new AuthResult(false, "Le mot de passe doit contenir au moins 6 caracteres.");
        }

        String table = getTableForRole(role);
        if (table == null) {
            return new AuthResult(false, "Role invalide : " + role);
        }

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();

            if (pseudoExists(conn, table, pseudo.trim())) {
                return new AuthResult(false, "Ce pseudo est deja pris.");
            }

            String hashedPassword = hashPassword(password);

            String sql = "INSERT INTO " + table + " (pseudo, password_hash) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, pseudo.trim());
            stmt.setString(2, hashedPassword);

            int rowsInserted = stmt.executeUpdate();

            if (rowsInserted > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                int newId = -1;
                if (generatedKeys.next()) {
                    newId = generatedKeys.getInt(1);
                }
                generatedKeys.close();
                stmt.close();

                System.out.println("[Auth] Inscription reussie pour " + pseudo + " (" + role + "), id=" + newId);
                return new AuthResult(true, "Inscription reussie !", newId, pseudo.trim(), role.toUpperCase());
            }

            stmt.close();
            return new AuthResult(false, "Erreur lors de l'inscription.");

        } catch (SQLException e) {
            System.err.println("[Auth] Erreur SQL lors de l'inscription : " + e.getMessage());
            return new AuthResult(false, "Erreur de base de donnees : " + e.getMessage());
        }
    }

    public static PlayerProfile getPlayerProfile(int userId) {
        String sql = "SELECT id, pseudo, parties_jouees, parties_gagnees, parties_perdues, score_total, last_login "
                + "FROM joueurs WHERE id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                rs.close();
                stmt.close();
                return null;
            }

            Timestamp lastLoginTs = rs.getTimestamp("last_login");
            PlayerProfile profile = new PlayerProfile(
                    rs.getInt("id"),
                    rs.getString("pseudo"),
                    rs.getInt("parties_jouees"),
                    rs.getInt("parties_gagnees"),
                    rs.getInt("parties_perdues"),
                    rs.getInt("score_total"),
                    lastLoginTs != null ? lastLoginTs.toLocalDateTime() : null);

            rs.close();
            stmt.close();
            return profile;
        } catch (SQLException e) {
            System.err.println("[Auth] Erreur SQL lors de la lecture du profil : " + e.getMessage());
            return null;
        }
    }

    public static String getPlayerPseudo(int userId) {
        String sql = "SELECT pseudo FROM joueurs WHERE id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                rs.close();
                stmt.close();
                return null;
            }

            String pseudo = rs.getString("pseudo");
            rs.close();
            stmt.close();
            return pseudo;
        } catch (SQLException e) {
            System.err.println("[Auth] Erreur SQL lors de la lecture du pseudo : " + e.getMessage());
            return null;
        }
    }

    public static AuthResult updatePlayerPseudo(int userId, String newPseudo) {
        if (newPseudo == null || newPseudo.trim().length() < 3) {
            return new AuthResult(false, "Le pseudo doit contenir au moins 3 caracteres.");
        }
        if (newPseudo.trim().length() > 50) {
            return new AuthResult(false, "Le pseudo ne peut pas depasser 50 caracteres.");
        }

        String normalizedPseudo = newPseudo.trim();

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();

            String currentPseudo = getPlayerPseudo(userId);
            if (currentPseudo == null) {
                return new AuthResult(false, "Joueur introuvable.");
            }
            if (currentPseudo.equalsIgnoreCase(normalizedPseudo)) {
                return new AuthResult(false, "Ce pseudo est deja le votre.");
            }

            if (pseudoExistsForOtherPlayer(conn, normalizedPseudo, userId)) {
                return new AuthResult(false, "Ce pseudo est deja pris.");
            }

            String sql = "UPDATE joueurs SET pseudo = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, normalizedPseudo);
            stmt.setInt(2, userId);
            int updatedRows = stmt.executeUpdate();
            stmt.close();

            if (updatedRows == 0) {
                return new AuthResult(false, "Joueur introuvable.");
            }

            return new AuthResult(true, "Pseudo mis a jour avec succes.", userId, normalizedPseudo, "JOUEUR");
        } catch (SQLIntegrityConstraintViolationException e) {
            return new AuthResult(false, "Ce pseudo est deja pris.");
        } catch (SQLException e) {
            System.err.println("[Auth] Erreur SQL lors de la mise a jour du pseudo : " + e.getMessage());
            return new AuthResult(false, "Erreur de base de donnees : " + e.getMessage());
        }
    }

    public static AuthResult updatePlayerPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            return new AuthResult(false, "Le mot de passe doit contenir au moins 6 caracteres.");
        }

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "UPDATE joueurs SET password_hash = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, hashPassword(newPassword));
            stmt.setInt(2, userId);
            int updatedRows = stmt.executeUpdate();
            stmt.close();

            if (updatedRows == 0) {
                return new AuthResult(false, "Joueur introuvable.");
            }

            return new AuthResult(true, "Mot de passe mis a jour avec succes.");
        } catch (SQLException e) {
            System.err.println("[Auth] Erreur SQL lors de la mise a jour du mot de passe : " + e.getMessage());
            return new AuthResult(false, "Erreur de base de donnees : " + e.getMessage());
        }
    }

    // ===================================================================
    // HELPER METHODS
    // ===================================================================

    private static String getTableForRole(String role) {
        if (role == null)
            return null;
        switch (role.toUpperCase()) {
            case "JOUEUR":
                return "joueurs";
            case "ARBITRE":
                return "arbitres";
            default:
                return null;
        }
    }

    private static boolean pseudoExists(Connection conn, String table, String pseudo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE pseudo = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, pseudo);
        ResultSet rs = stmt.executeQuery();
        rs.next();
        boolean exists = rs.getInt(1) > 0;
        rs.close();
        stmt.close();
        return exists;
    }

    private static boolean pseudoExistsForOtherPlayer(Connection conn, String pseudo, int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM joueurs WHERE pseudo = ? AND id <> ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, pseudo);
        stmt.setInt(2, userId);
        ResultSet rs = stmt.executeQuery();
        rs.next();
        boolean exists = rs.getInt(1) > 0;
        rs.close();
        stmt.close();
        return exists;
    }

    private static void updateLastLogin(Connection conn, String table, int userId) {
        try {
            String sql = "UPDATE " + table + " SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Auth] Erreur lors de la mise a jour de last_login : " + e.getMessage());
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 non disponible", e);
        }
    }
}
