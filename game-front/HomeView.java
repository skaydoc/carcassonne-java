import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class HomeView {

    private final Runnable onLogout;
    private final Scene scene;

    public HomeView(Runnable onLogout, Scene scene) {
        this.onLogout = onLogout;
        this.scene = scene;
    }

    public Parent createContent() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        // --- Top Menu ---
        HBox topMenu = new HBox(20);
        topMenu.setAlignment(Pos.CENTER);
        topMenu.getStyleClass().add("menu-bar");

        Button historyBtn = new Button("Historique des parties");
        Button chatBtn = new Button("Chat Global");
        Button top10Btn = new Button("Top 10");
        Button profileBtn = new Button("Profil");

        historyBtn.getStyleClass().add("menu-button");
        chatBtn.getStyleClass().add("menu-button");
        top10Btn.getStyleClass().add("menu-button");
        profileBtn.getStyleClass().add("menu-button");

        // Naviguer vers le Chat General
        String pseudo = "Joueur";
        AuthResult authForChat = LoginView.getLastAuthResult();
        if (authForChat != null && authForChat.getPseudo() != null) {
            pseudo = authForChat.getPseudo();
        }
        final String chatPseudo = pseudo;
        chatBtn.setOnAction(e -> {
            ChatView chatView = new ChatView(chatPseudo, "JOUEUR", () -> {
                scene.setRoot(createContent());
            });
            scene.setRoot(chatView.createContent());
        });

        // Naviguer vers Top 10
        top10Btn.setOnAction(e -> {
            Top10View top10 = new Top10View(() -> scene.setRoot(createContent()));
            scene.setRoot(top10.createContent());
        });

        historyBtn.setOnAction(e -> {
            PlayerHistoryView historyView = new PlayerHistoryView(() -> scene.setRoot(createContent()));
            scene.setRoot(historyView.createContent());
        });

        // Naviguer vers Profil
        profileBtn.setOnAction(e -> {
            ProfileView profileView = new ProfileView(() -> scene.setRoot(createContent()));
            scene.setRoot(profileView.createContent());
        });

        topMenu.getChildren().addAll(historyBtn, chatBtn, top10Btn, profileBtn);
        root.setTop(topMenu);

        // --- Center Content ---
        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);

        // Afficher le pseudo du joueur connecte
        String playerPseudo = "Joueur";
        AuthResult authInfo = LoginView.getLastAuthResult();
        if (authInfo != null && authInfo.getPseudo() != null) {
            playerPseudo = authInfo.getPseudo();
        }
        Label welcomeLabel = new Label("Bienvenue " + playerPseudo + " !");
        welcomeLabel.getStyleClass().add("welcome-text");

        Button joinGameBtn = new Button("Rejoindre une partie");
        joinGameBtn.getStyleClass().addAll("button", "button-join");
        joinGameBtn.setPrefWidth(250);
        final String gamePseudo = playerPseudo;
        final int gameUserId = authInfo != null ? authInfo.getUserId() : -1;
        joinGameBtn.setOnAction(e -> {
            LobbyView lobbyView = new LobbyView(gamePseudo, gameUserId,
                    () -> scene.setRoot(createContent()), scene);
            scene.setRoot(lobbyView.createContent());
        });

        Button logoutBtn = new Button("Deconnexion");
        logoutBtn.getStyleClass().addAll("button", "button-logout");
        logoutBtn.setPrefWidth(250);
        logoutBtn.setOnAction(e -> onLogout.run());

        Button quitBtn = new Button("Quitter le jeu");
        quitBtn.getStyleClass().addAll("button", "button-quit");
        quitBtn.setPrefWidth(250);
        quitBtn.setOnAction(e -> handleQuitRequest());

        centerBox.getChildren().addAll(welcomeLabel, joinGameBtn, logoutBtn, quitBtn);
        root.setCenter(centerBox);

        return root;
    }

    private void handleQuitRequest() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitter le jeu");
        alert.setHeaderText(null);
        alert.setContentText("Etes-vous sur de vouloir quitter le jeu ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
            System.exit(0);
        }
    }
}
