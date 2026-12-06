/**
 * Résultat d'une opération d'authentification (login ou register).
 */
public class AuthResult {

    private final boolean success;
    private final String message;
    private final int userId;
    private final String pseudo;
    private final String role;

    /**
     * Constructeur pour un résultat réussi.
     */
    public AuthResult(boolean success, String message, int userId, String pseudo, String role) {
        this.success = success;
        this.message = message;
        this.userId = userId;
        this.pseudo = pseudo;
        this.role = role;
    }

    /**
     * Constructeur pour un résultat échoué (sans infos utilisateur).
     */
    public AuthResult(boolean success, String message) {
        this(success, message, -1, null, null);
    }

    // ===== Getters =====

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public int getUserId() {
        return userId;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        if (success) {
            return String.format("[AuthResult] SUCCESS — %s (id=%d, pseudo=%s, role=%s)", message, userId, pseudo,
                    role);
        } else {
            return String.format("[AuthResult] FAILED — %s", message);
        }
    }
}
