import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class PlayerHistoryView {

    private final Runnable onBack;

    public PlayerHistoryView(Runnable onBack) {
        this.onBack = onBack;
    }

    public Parent createContent() {
        VBox root = new VBox(18);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("root");

        Label title = new Label("Mes 3 dernieres parties");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Retrouvez vos parties les plus recentes.");
        subtitle.getStyleClass().add("profile-subtitle");

        VBox content = new VBox(14);
        content.setMaxWidth(900);
        content.setFillWidth(true);

        AuthResult auth = LoginView.getLastAuthResult();
        if (auth == null || auth.getUserId() <= 0) {
            Label errorLabel = new Label("Aucun joueur connecte.");
            errorLabel.getStyleClass().add("profile-message");
            content.getChildren().add(errorLabel);
        } else {
            List<GameService.GameInfo> games = GameService.getRecentGamesForPlayer(auth.getUserId(), 3);
            if (games.isEmpty()) {
                Label emptyLabel = new Label("Aucune partie trouvee pour ce joueur.");
                emptyLabel.getStyleClass().add("profile-message");
                content.getChildren().add(emptyLabel);
            } else {
                for (GameService.GameInfo game : games) {
                    content.getChildren().add(createGameCard(game));
                }
            }
        }

        Button backButton = new Button("Retour");
        backButton.getStyleClass().add("button-secondary");
        backButton.setMaxWidth(220);
        backButton.setOnAction(e -> onBack.run());

        root.getChildren().addAll(title, subtitle, content, backButton);
        return root;
    }

    private VBox createGameCard(GameService.GameInfo game) {
        VBox card = new VBox(10);
        card.getStyleClass().add("profile-card");
        card.setPadding(new Insets(18));

        Label matchTitle = new Label("Partie #" + game.id);
        matchTitle.getStyleClass().add("profile-section-title");

        Label statusLabel = new Label("Statut : " + game.statut + " | Arbitrage : " + game.typeArbitrage);
        statusLabel.getStyleClass().add("profile-hint");

        VBox playersBox = new VBox(6);
        playersBox.getChildren().add(createPlayerRow(game.joueur1Pseudo, game.scoreJoueur1));
        playersBox.getChildren().add(createPlayerRow(game.joueur2Pseudo, game.scoreJoueur2));

        if (game.joueur3Pseudo != null) {
            playersBox.getChildren().add(createPlayerRow(game.joueur3Pseudo, game.scoreJoueur3));
        }
        if (game.joueur4Pseudo != null) {
            playersBox.getChildren().add(createPlayerRow(game.joueur4Pseudo, game.scoreJoueur4));
        }

        String arbitre = game.arbitrePseudo == null || game.arbitrePseudo.trim().isEmpty()
                ? "Aucun arbitre"
                : game.arbitrePseudo;
        Label arbitreLabel = new Label("Arbitre : " + arbitre);
        arbitreLabel.getStyleClass().add("profile-info-value");

        card.getChildren().addAll(matchTitle, statusLabel, playersBox, arbitreLabel);
        return card;
    }

    private HBox createPlayerRow(String pseudo, int score) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label pseudoLabel = new Label(pseudo);
        pseudoLabel.getStyleClass().add("profile-info-label");

        Label scoreLabel = new Label("Score : " + score);
        scoreLabel.getStyleClass().add("profile-info-value");

        row.getChildren().addAll(pseudoLabel, scoreLabel);
        return row;
    }
}
