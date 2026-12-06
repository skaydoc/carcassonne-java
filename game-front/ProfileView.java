import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

public class ProfileView {

    private final Runnable onBack;
    private AuthService.PlayerProfile profile;

    public ProfileView(Runnable onBack) {
        this.onBack = onBack;
    }

    public Parent createContent() {
        VBox root = new VBox(14);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(18, 24, 18, 24));
        root.getStyleClass().add("root");

        Label title = new Label("Profil Joueur");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Consultez vos informations et mettez a jour votre compte.");
        subtitle.getStyleClass().add("profile-subtitle");

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(520);
        messageLabel.getStyleClass().add("profile-message");

        AuthResult auth = LoginView.getLastAuthResult();
        profile = auth == null || auth.getUserId() <= 0 ? null : AuthService.getPlayerProfile(auth.getUserId());

        VBox profileCard = createSectionCard("Informations du joueur");
        Label pseudoValue = createInfoValue(profile == null ? "Aucun joueur connecte." : profile.getPseudo());
        Label scoreValue = createInfoValue(profile == null ? "-" : String.valueOf(profile.getScoreTotal()));
        Label winsValue = createInfoValue(profile == null ? "-" : String.valueOf(profile.getPartiesGagnees()));
        Label lossesValue = createInfoValue(profile == null ? "-" : String.valueOf(profile.getPartiesPerdues()));
        Label lastLoginValue = createInfoValue(profile == null ? "-" : formatLastLogin(profile));

        profileCard.getChildren().addAll(
                createInfoRow("Pseudo", pseudoValue),
                createInfoRow("Score total", scoreValue),
                createInfoRow("Parties gagnees", winsValue),
                createInfoRow("Parties perdues", lossesValue),
                createInfoRow("Derniere connexion", lastLoginValue));

        TextField newPseudoField = new TextField();
        newPseudoField.setPromptText("Nouveau pseudo");
        newPseudoField.setMaxWidth(Double.MAX_VALUE);
        newPseudoField.getStyleClass().add("text-field");

        Button updatePseudoBtn = new Button("Modifier le pseudo");
        updatePseudoBtn.getStyleClass().add("button-primary");
        updatePseudoBtn.setMaxWidth(Double.MAX_VALUE);

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Nouveau mot de passe");
        newPasswordField.setMaxWidth(Double.MAX_VALUE);
        newPasswordField.getStyleClass().add("text-field");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirmer le mot de passe");
        confirmPasswordField.setMaxWidth(Double.MAX_VALUE);
        confirmPasswordField.getStyleClass().add("text-field");

        Button updatePasswordBtn = new Button("Modifier le mot de passe");
        updatePasswordBtn.getStyleClass().add("button-primary");
        updatePasswordBtn.setMaxWidth(Double.MAX_VALUE);

        Button backButton = new Button("Retour");
        backButton.getStyleClass().add("button-secondary");
        backButton.setMaxWidth(320);
        backButton.setOnAction(e -> onBack.run());

        VBox pseudoCard = createSectionCard("Modifier le pseudo");
        Label pseudoHint = new Label("Choisissez un pseudo unique entre 3 et 50 caracteres.");
        pseudoHint.getStyleClass().add("profile-hint");
        pseudoCard.getChildren().addAll(pseudoHint, newPseudoField, updatePseudoBtn);

        VBox passwordCard = createSectionCard("Modifier le mot de passe");
        Label passwordHint = new Label("Le mot de passe doit contenir au moins 6 caracteres.");
        passwordHint.getStyleClass().add("profile-hint");
        passwordCard.getChildren().addAll(passwordHint, newPasswordField, confirmPasswordField, updatePasswordBtn);

        updatePseudoBtn.setOnAction(e -> {
            AuthResult current = LoginView.getLastAuthResult();
            if (current == null) {
                showFeedback(messageLabel, false, "Session utilisateur introuvable.");
                return;
            }

            String newPseudo = newPseudoField.getText() != null ? newPseudoField.getText().trim() : "";
            AuthResult result = AuthService.updatePlayerPseudo(current.getUserId(), newPseudo);

            if (result.isSuccess()) {
                LoginView.setLastAuthResult(new AuthResult(
                        true,
                        current.getMessage(),
                        current.getUserId(),
                        result.getPseudo(),
                        current.getRole()));

                profile = AuthService.getPlayerProfile(current.getUserId());
                pseudoValue.setText(profile.getPseudo());
                scoreValue.setText(String.valueOf(profile.getScoreTotal()));
                winsValue.setText(String.valueOf(profile.getPartiesGagnees()));
                lossesValue.setText(String.valueOf(profile.getPartiesPerdues()));
                lastLoginValue.setText(formatLastLogin(profile));
                newPseudoField.clear();
            }
            showFeedback(messageLabel, result.isSuccess(), result.getMessage());
        });

        updatePasswordBtn.setOnAction(e -> {
            AuthResult current = LoginView.getLastAuthResult();
            if (current == null) {
                showFeedback(messageLabel, false, "Session utilisateur introuvable.");
                return;
            }

            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (newPassword == null || newPassword.isEmpty() || confirmPassword == null || confirmPassword.isEmpty()) {
                showFeedback(messageLabel, false, "Veuillez remplir les deux champs de mot de passe.");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                showFeedback(messageLabel, false, "La confirmation du mot de passe ne correspond pas.");
                return;
            }

            AuthResult result = AuthService.updatePlayerPassword(current.getUserId(), newPassword);
            if (result.isSuccess()) {
                newPasswordField.clear();
                confirmPasswordField.clear();
            }
            showFeedback(messageLabel, result.isSuccess(), result.getMessage());
        });

        HBox topRow = new HBox(16);
        topRow.setAlignment(Pos.TOP_CENTER);
        topRow.getStyleClass().add("profile-actions-row");
        HBox.setHgrow(pseudoCard, Priority.ALWAYS);
        HBox.setHgrow(passwordCard, Priority.ALWAYS);
        HBox.setHgrow(profileCard, Priority.ALWAYS);
        profileCard.getStyleClass().add("profile-summary-card");
        profileCard.setMaxWidth(Double.MAX_VALUE);
        pseudoCard.setMaxWidth(Double.MAX_VALUE);
        passwordCard.setMaxWidth(Double.MAX_VALUE);
        topRow.getChildren().addAll(profileCard, pseudoCard, passwordCard);

        VBox content = new VBox(14);
        content.setMaxWidth(1280);
        content.setFillWidth(true);
        content.getChildren().addAll(topRow, messageLabel, backButton);

        root.getChildren().addAll(
                title,
                subtitle,
                content);

        return root;
    }

    private void showFeedback(Label messageLabel, boolean success, String message) {
        messageLabel.setStyle(success ? "-fx-text-fill: #51cf66;" : "-fx-text-fill: #ff6b6b;");
        messageLabel.setText(message);

        Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
        alert.setTitle(success ? "Profil" : "Validation profil");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String formatProfileInfo(AuthService.PlayerProfile data) {
        if (data == null) {
            return "Impossible de charger les informations du joueur.";
        }

        String lastLoginText = data.getLastLogin() == null
                ? "Jamais"
                : data.getLastLogin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return "Pseudo: " + data.getPseudo()
                + " | Score total: " + data.getScoreTotal()
                + " | Parties: " + data.getPartiesJouees()
                + " (G: " + data.getPartiesGagnees() + ", P: " + data.getPartiesPerdues() + ")"
                + " | Derniere connexion: " + lastLoginText;
    }

    private String formatLastLogin(AuthService.PlayerProfile data) {
        if (data == null || data.getLastLogin() == null) {
            return "Jamais";
        }
        return data.getLastLogin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    private VBox createSectionCard(String titleText) {
        VBox card = new VBox(12);
        card.getStyleClass().add("profile-card");
        card.setPadding(new Insets(16));
        card.setFillWidth(true);

        Label title = new Label(titleText);
        title.getStyleClass().add("profile-section-title");
        card.getChildren().add(title);
        return card;
    }

    private HBox createInfoRow(String labelText, Label valueLabel) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("profile-info-row");

        Label label = new Label(labelText + " :");
        label.getStyleClass().add("profile-info-label");
        label.setMinWidth(150);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(label, spacer, valueLabel);
        return row;
    }

    private Label createInfoValue(String text) {
        Label value = new Label(text);
        value.getStyleClass().add("profile-info-value");
        value.setWrapText(true);
        return value;
    }
}
