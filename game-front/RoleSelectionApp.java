import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.Optional;

public class RoleSelectionApp {

    private Parent rootContent;

    public Parent createContent() {
        if (rootContent == null) {
            initContent();
        }
        return rootContent;
    }

    // Initialize the main selection screen
    private void initContent() {
        VBox root = new VBox(40);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        Label title = new Label("Sélection du rôle");
        title.getStyleClass().add("title");

        HBox cards = new HBox(40);
        cards.setAlignment(Pos.CENTER);

        cards.getChildren().addAll(
                createCard("JOUEUR", "Place les tuiles\net joue la partie", "role-card-player",
                        () -> switchToLogin("JOUEUR")),
                createCard("SPECTATEUR", "Observe la partie\nsans intervenir", "role-card-spectator",
                        () -> handleSpectatorEntry()),
                createCard("ARBITRE", "Supervise, valide\net arbitre le jeu", "role-card-referee",
                        () -> switchToLogin("ARBITRE")));

        root.getChildren().addAll(title, cards);
        rootContent = root;
    }

    // Handle spectator entry — ask for a pseudo, create temp account, go to
    // SpectatorView
    private void handleSpectatorEntry() {
        if (rootContent == null || rootContent.getScene() == null)
            return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Mode Spectateur");
        dialog.setHeaderText("Entrez votre pseudo de spectateur");
        dialog.setContentText("Pseudo :");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(pseudo -> {
            if (pseudo.trim().isEmpty()) {
                return;
            }

            // Créer le spectateur temporaire en DB
            int specId = SpectatorService.createTemporarySpectator(pseudo.trim());

            javafx.scene.Scene scene = rootContent.getScene();

            SpectatorView spectatorView = new SpectatorView(
                    pseudo.trim(),
                    specId,
                    () -> {
                        // Logout callback: supprimer le spectateur temporaire et revenir
                        SpectatorService.deleteSpectator(specId);
                        scene.setRoot(rootContent);
                    },
                    scene);

            scene.setRoot(spectatorView.createContent());
        });
    }

    // Helper to switch the scene root to LoginView
    private void switchToLogin(String roleType) {
        if (rootContent == null || rootContent.getScene() == null)
            return;

        javafx.scene.Scene scene = rootContent.getScene();

        LoginView loginView = new LoginView(roleType,
                () -> {
                    // Callback to go back: Restore original content
                    scene.setRoot(rootContent);
                },
                () -> {
                    // Callback on success
                    if ("ARBITRE".equals(roleType)) {
                        RefereeHomeView refereeView = new RefereeHomeView(() -> {
                            // Logout callback
                            scene.setRoot(rootContent);
                        }, scene);
                        scene.setRoot(refereeView.createContent());
                    } else {
                        // Default to Player Home
                        HomeView homeView = new HomeView(() -> {
                            // Logout callback
                            scene.setRoot(rootContent);
                        }, scene);
                        scene.setRoot(homeView.createContent());
                    }
                });

        scene.setRoot(loginView.createContent());
    }

    private VBox createCard(String title, String desc, String roleStyleClass, Runnable onClick) {
        Label t = new Label(title);
        t.getStyleClass().add("card-title");

        Label d = new Label(desc);
        d.getStyleClass().add("card-desc");

        VBox card = new VBox(15, t, d);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(25));
        card.getStyleClass().add("role-card");
        card.getStyleClass().add(roleStyleClass);

        // Hover Effect
        ScaleTransition hover = new ScaleTransition(Duration.millis(200), card);
        card.setOnMouseEntered(e -> {
            hover.setToX(1.05);
            hover.setToY(1.05);
            hover.playFromStart();
        });
        card.setOnMouseExited(e -> {
            hover.setToX(1);
            hover.setToY(1);
            hover.playFromStart();
        });

        // Click Action
        if (onClick != null) {
            card.setOnMouseClicked(e -> onClick.run());
        }

        return card;
    }
}
