import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LoginView {

    private final Runnable onBack;
    private final Runnable onLoginSuccess;
    private final String roleType;

    // Stocke les infos de l'utilisateur connecte
    private static AuthResult lastAuthResult;

    public LoginView(String roleType, Runnable onBack, Runnable onLoginSuccess) {
        this.roleType = roleType;
        this.onBack = onBack;
        this.onLoginSuccess = onLoginSuccess;
    }

    /**
     * Retourne le dernier resultat d'authentification reussi.
     * Permet aux autres vues d'acceder aux infos utilisateur.
     */
    public static AuthResult getLastAuthResult() {
        return lastAuthResult;
    }

    public static void setLastAuthResult(AuthResult authResult) {
        lastAuthResult = authResult;
    }

    public Parent createContent() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        Label title = new Label("Connexion " + roleType);
        title.getStyleClass().add("title");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Pseudo");
        usernameField.setMaxWidth(300);
        usernameField.getStyleClass().add("text-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setMaxWidth(300);
        passwordField.getStyleClass().add("text-field");

        // Label pour afficher les messages d'erreur ou de succes
        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("message-label");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);

        // ===== Bouton CONNEXION =====
        Button loginButton = new Button("Se connecter");
        loginButton.getStyleClass().add("button-primary");
        loginButton.setMaxWidth(300);
        loginButton.setOnAction(e -> {
            String pseudo = usernameField.getText().trim();
            String password = passwordField.getText();

            if (pseudo.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Veuillez remplir tous les champs.");
                messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                return;
            }

            // Appel au service d'authentification
            messageLabel.setText("Connexion en cours...");
            messageLabel.setStyle("-fx-text-fill: #aaaaaa;");

            AuthResult result = AuthService.login(pseudo, password, roleType);

            if (result.isSuccess()) {
                setLastAuthResult(result);
                messageLabel.setText(result.getMessage());
                messageLabel.setStyle("-fx-text-fill: #51cf66;");
                System.out.println(result);

                if (onLoginSuccess != null) {
                    onLoginSuccess.run();
                }
            } else {
                messageLabel.setText(result.getMessage());
                messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                System.out.println(result);
            }
        });

        // ===== Bouton INSCRIPTION =====
        Button registerButton = new Button("Creer un compte");
        registerButton.getStyleClass().add("button-secondary");
        registerButton.setMaxWidth(300);
        registerButton.setOnAction(e -> {
            String pseudo = usernameField.getText().trim();
            String password = passwordField.getText();

            if (pseudo.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Veuillez remplir tous les champs.");
                messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                return;
            }

            AuthResult result = AuthService.register(pseudo, password, roleType);

            if (result.isSuccess()) {
                messageLabel.setText(result.getMessage() + " Vous pouvez maintenant vous connecter.");
                messageLabel.setStyle("-fx-text-fill: #51cf66;");
                System.out.println(result);
            } else {
                messageLabel.setText(result.getMessage());
                messageLabel.setStyle("-fx-text-fill: #ff6b6b;");
                System.out.println(result);
            }
        });

        // ===== Bouton RETOUR =====
        Button backButton = new Button("Retour");
        backButton.getStyleClass().add("button-secondary");
        backButton.setMaxWidth(300);
        backButton.setOnAction(e -> onBack.run());

        // Layout des boutons
        HBox buttonRow = new HBox(15);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.getChildren().add(loginButton);

        // Bouton inscription visible uniquement pour les joueurs (pas pour les arbitres)
        if (!"ARBITRE".equalsIgnoreCase(roleType)) {
            buttonRow.getChildren().add(registerButton);
        }

        root.getChildren().addAll(title, usernameField, passwordField, messageLabel, buttonRow, backButton);

        return root;
    }
}
