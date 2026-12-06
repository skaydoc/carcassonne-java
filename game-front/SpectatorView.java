import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Vue Spectateur : affiche les parties en cours (2-4 joueurs).
 * Chaque carte de match est cliquable et affiche joueurs, scores, et arbitrage.
 * Contient une navbar avec accès au Chat Général.
 */
public class SpectatorView {

    private final String pseudo;
    private final int spectatorId;
    private final Runnable onDisconnect;
    private final Scene scene;

    public SpectatorView(String pseudo, int spectatorId, Runnable onDisconnect, Scene scene) {
        this.pseudo = pseudo;
        this.spectatorId = spectatorId;
        this.onDisconnect = onDisconnect;
        this.scene = scene;
    }

    public Parent createContent() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        // ===== TOP: Navbar =====
        HBox navbar = new HBox(20);
        navbar.setAlignment(Pos.CENTER);
        navbar.getStyleClass().add("menu-bar");
        navbar.setPadding(new Insets(12, 20, 12, 20));

        Label spectatorLabel = new Label("SPECTATEUR : " + pseudo);
        spectatorLabel.setStyle("-fx-text-fill: #d4a017; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button chatBtn = new Button("Chat Général");
        chatBtn.getStyleClass().add("menu-button");
        chatBtn.setOnAction(e -> {
            ChatView chatView = new ChatView(pseudo, "SPECTATEUR", () -> {
                scene.setRoot(createContent());
            });
            scene.setRoot(chatView.createContent());
        });

        Button refreshBtn = new Button("Rafraîchir");
        refreshBtn.getStyleClass().add("menu-button");

        Button top10Btn = new Button("Top 10");
        top10Btn.getStyleClass().add("menu-button");
        top10Btn.setOnAction(e -> {
            Top10View top10 = new Top10View(() -> scene.setRoot(createContent()));
            scene.setRoot(top10.createContent());
        });

        Button disconnectBtn = new Button("Quitter");
        disconnectBtn.getStyleClass().add("menu-button");
        disconnectBtn.setStyle("-fx-text-fill: #ff6b6b;");
        disconnectBtn.setOnAction(ev -> {
            if (onDisconnect != null) {
                onDisconnect.run();
            }
        });

        navbar.getChildren().addAll(spectatorLabel, spacer, chatBtn, top10Btn, refreshBtn, disconnectBtn);
        root.setTop(navbar);

        // ===== CENTER: Liste des parties =====
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(20, 40, 20, 40));
        contentBox.setAlignment(Pos.TOP_CENTER);

        Label pageTitle = new Label("Parties en cours");
        pageTitle.setStyle(
                "-fx-font-size: 28px; -fx-font-family: 'Serif'; -fx-text-fill: #f2e6d4; -fx-font-weight: bold;");

        FlowPane gamesGrid = new FlowPane();
        gamesGrid.setHgap(20);
        gamesGrid.setVgap(20);
        gamesGrid.setAlignment(Pos.CENTER);
        gamesGrid.setPadding(new Insets(15, 0, 0, 0));

        loadGames(gamesGrid);

        refreshBtn.setOnAction(e -> {
            gamesGrid.getChildren().clear();
            loadGames(gamesGrid);
        });

        contentBox.getChildren().addAll(pageTitle, gamesGrid);

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(scrollPane);

        return root;
    }

    /**
     * Charge les parties en cours depuis la base de données.
     */
    private void loadGames(FlowPane gamesGrid) {
        List<GameService.GameInfo> games = GameService.getActiveGames();

        if (games.isEmpty()) {
            Label noGames = new Label("Aucune partie en cours pour le moment.");
            noGames.setStyle("-fx-text-fill: #8c6a3d; -fx-font-size: 16px;");
            gamesGrid.getChildren().add(noGames);
            return;
        }

        for (GameService.GameInfo game : games) {
            VBox card = createGameCard(game);
            gamesGrid.getChildren().add(card);
        }
    }

    /**
     * Crée une carte visuelle pour une partie (2-4 joueurs + arbitrage).
     */
    private VBox createGameCard(GameService.GameInfo game) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setPrefWidth(300);
        card.setStyle(cardStyle(false));

        // === Header: Match #ID + nombre de joueurs ===
        Label matchTitle = new Label("Match #" + game.id);
        matchTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3b2f25;");

        Label playerCountLabel = new Label(game.getPlayerCount() + " Joueurs");
        playerCountLabel.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: white; " +
                        "-fx-background-color: #8c6a3d; -fx-background-radius: 8; -fx-padding: 2 8;");

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER);
        headerRow.getChildren().addAll(matchTitle, playerCountLabel);

        // === Statut ===
        Label statusLabel = new Label("EN COURS");
        statusLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;");

        // === Joueurs + Scores ===
        VBox playersBox = new VBox(4);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.setPadding(new Insets(5, 0, 5, 0));

        playersBox.getChildren().add(createPlayerRow(game.joueur1Pseudo, game.scoreJoueur1, "#2196F3"));
        playersBox.getChildren().add(createVsLabel());
        playersBox.getChildren().add(createPlayerRow(game.joueur2Pseudo, game.scoreJoueur2, "#f44336"));

        if (game.joueur3Pseudo != null) {
            playersBox.getChildren().add(createVsLabel());
            playersBox.getChildren().add(createPlayerRow(game.joueur3Pseudo, game.scoreJoueur3, "#FF9800"));
        }

        if (game.joueur4Pseudo != null) {
            playersBox.getChildren().add(createVsLabel());
            playersBox.getChildren().add(createPlayerRow(game.joueur4Pseudo, game.scoreJoueur4, "#9C27B0"));
        }

        // === Séparateur ===
        Region separator = new Region();
        separator.setPrefHeight(1);
        separator.setMaxWidth(220);
        separator.setStyle("-fx-background-color: #c4b89e;");

        // === Section Arbitrage ===
        VBox arbitrageBox = createArbitrageSection(game);

        // === Footer ===
        Label observeLabel = new Label("Cliquer pour observer");
        observeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #8c6a3d; -fx-font-style: italic;");

        card.getChildren().addAll(headerRow, statusLabel, playersBox, separator, arbitrageBox, observeLabel);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(cardStyle(true)));
        card.setOnMouseExited(e -> card.setStyle(cardStyle(false)));

        // Click
        card.setOnMouseClicked(e -> {
            System.out.println("[Spectateur] Observation du match #" + game.id);
        });

        return card;
    }

    /**
     * Crée la section arbitrage avec le type et le nom de l'arbitre.
     */
    private VBox createArbitrageSection(GameService.GameInfo game) {
        VBox box = new VBox(3);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(5, 0, 5, 0));

        boolean isManuel = "manuel".equalsIgnoreCase(game.typeArbitrage);

        // Type d'arbitrage
        Label typeLabel = new Label(isManuel ? "Arbitrage Manuel" : "Arbitrage Automatique");
        typeLabel.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; " +
                        "-fx-text-fill: " + (isManuel ? "#FF9800" : "#4CAF50") + ";");

        box.getChildren().add(typeLabel);

        // Si manuel, afficher le nom de l'arbitre ou "Arbitrage en cours"
        if (isManuel) {
            Label arbitreLabel;
            if (game.arbitrePseudo != null && !game.arbitrePseudo.isEmpty()) {
                arbitreLabel = new Label("Arbitre : " + game.arbitrePseudo);
                arbitreLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #3b2f25; -fx-font-weight: bold;");
            } else {
                arbitreLabel = new Label("Arbitrage en cours...");
                arbitreLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #e67e22; -fx-font-style: italic;");
            }
            box.getChildren().add(arbitreLabel);
        }

        return box;
    }

    /**
     * Crée une ligne d'affichage joueur (pseudo + score).
     */
    private HBox createPlayerRow(String pseudo, int score, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);

        Label playerName = new Label(pseudo);
        playerName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #3b2f25;");

        Label scoreLabel = new Label(score + " pts");
        scoreLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        row.getChildren().addAll(playerName, scoreLabel);
        return row;
    }

    /**
     * Label "VS" entre les joueurs.
     */
    private Label createVsLabel() {
        Label vs = new Label("vs");
        vs.setStyle("-fx-font-size: 11px; -fx-text-fill: #8c6a3d;");
        return vs;
    }

    /**
     * Style CSS de la carte (normal vs hover).
     */
    private String cardStyle(boolean hovered) {
        if (hovered) {
            return "-fx-background-color: #f5ead6;" +
                    "-fx-background-radius: 15;" +
                    "-fx-effect: dropshadow(gaussian, rgba(212, 160, 23, 0.6), 18, 0.3, 0, 4);" +
                    "-fx-cursor: hand;" +
                    "-fx-scale-x: 1.03; -fx-scale-y: 1.03;";
        } else {
            return "-fx-background-color: #eadfc8;" +
                    "-fx-background-radius: 15;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.4), 12, 0.2, 0, 4);" +
                    "-fx-cursor: hand;";
        }
    }
}
