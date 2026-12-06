import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import ui.ReflectorClient;
import ui.ReflectorGameController;

import java.util.HashMap;
import java.util.Map;

/**
 * Vue lobby : créer une partie ou rejoindre une partie en attente.
 * Utilise le Réflecteur WebSocket pour la découverte des parties.
 */
public class LobbyView {

    private final Scene scene;
    private final Runnable onBack;
    private final String myPseudo;
    private final int myUserId;

    private ReflectorClient wsClient;
    private VBox gameListBox;
    private Map<String, Long> availableGames = new HashMap<>(); // HostPseudo -> Seed
    private Timeline broadcastTimeline;
    private long myCreatedSeed = -1;

    public LobbyView(String myPseudo, int myUserId, Runnable onBack, Scene scene) {
        this.myPseudo = myPseudo;
        this.myUserId = myUserId;
        this.onBack = onBack;
        this.scene = scene;
        
        initWebSocket();
    }

    private void initWebSocket() {
        try {
            // Se connecter au réflecteur via l'IP WSL pour plus de stabilité depuis Windows
            wsClient = new ReflectorClient(System.getenv().getOrDefault("REFLECTOR_URL", "ws://localhost:3000"), myPseudo);
            wsClient.setOnMessageReceived(this::handleLobbyMessage);
            wsClient.connect();
        } catch (Exception e) {
            System.err.println("[Lobby] Erreur connexion WebSocket: " + e.getMessage());
        }
    }

    private void handleLobbyMessage(String message) {
        if (message == null) return;
        Platform.runLater(() -> {
            String[] parts = message.split(" ");
            if (parts.length < 2) return;

            String sender = parts[0];
            String action = parts[1];

            if (sender.equals(myPseudo)) return;

            switch (action) {
                case "CREATE_GAME" -> {
                    if (parts.length >= 3) {
                        long seed = Long.parseLong(parts[2]);
                        availableGames.put(sender, seed);
                        updateGameListUI();
                    }
                }
                case "JOIN_GAME" -> {
                    if (parts.length >= 3) {
                        String targetHost = parts[2];
                        if (targetHost.equals(myPseudo) && myCreatedSeed != -1) {
                            // Quelqu'un a rejoint MA partie !
                            stopBroadcast();
                            launchGame(0, myCreatedSeed, myPseudo, sender, 0);
                        }
                    }
                }
            }
        });
    }

    public Parent createContent() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1a1a2e;");

        // === Top Bar ===
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 20, 12, 20));
        topBar.setStyle("-fx-background-color: #16213e; -fx-border-width: 0 0 2 0; -fx-border-color: #0f3460;");

        Label title = new Label("Lobby Carcassonne (Reflector)");
        title.setFont(Font.font("SansSerif", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #e94560;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label pseudoLabel = new Label("Connecté: " + myPseudo);
        pseudoLabel.setStyle("-fx-text-fill: #a8a8b3; -fx-font-size: 13;");

        Button backBtn = new Button("Retour");
        backBtn.setStyle("-fx-background-color: #533483; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-background-radius: 8; -fx-padding: 8 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> {
            cleanup();
            onBack.run();
        });

        topBar.getChildren().addAll(title, spacer, pseudoLabel, backBtn);
        root.setTop(topBar);

        // === Center ===
        VBox center = new VBox(25);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(30, 40, 30, 40));

        // Bouton créer une partie
        Button createBtn = new Button("Créer une partie");
        createBtn.setStyle("-fx-background-color: #e94560; -fx-text-fill: white; -fx-font-size: 16; " +
                "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 14 40; -fx-cursor: hand;");
        createBtn.setOnAction(e -> handleCreateGame(center, createBtn));

        // Séparateur
        Label orLabel = new Label("— ou rejoindre une partie existante —");
        orLabel.setStyle("-fx-text-fill: #666680; -fx-font-size: 13;");

        // Liste des parties en attente
        gameListBox = new VBox(10);
        gameListBox.setAlignment(Pos.TOP_CENTER);
        
        updateGameListUI();

        center.getChildren().addAll(createBtn, orLabel, gameListBox);
        root.setCenter(center);

        return root;
    }

    private void handleCreateGame(VBox center, Button createBtn) {
        myCreatedSeed = System.currentTimeMillis();
        
        // Remplacer le bouton par un message d'attente
        createBtn.setDisable(true);
        createBtn.setText("Attente sur le Réflecteur...");

        VBox waitingBox = new VBox(15);
        waitingBox.setAlignment(Pos.CENTER);
        waitingBox.setPadding(new Insets(20));
        waitingBox.setStyle("-fx-background-color: #16213e; -fx-background-radius: 12; " +
                "-fx-border-color: #0f3460; -fx-border-radius: 12; -fx-border-width: 2;");

        Label waitLabel = new Label("Votre partie est visible par les autres.");
        waitLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 16; -fx-font-weight: bold;");

        Label hostLabel = new Label("En attente d'un adversaire...");
        hostLabel.setStyle("-fx-text-fill: #a8a8b3; -fx-font-size: 14;");

        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle("-fx-background-color: #533483; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-background-radius: 8; -fx-padding: 8 20; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> {
            stopBroadcast();
            myCreatedSeed = -1;
            scene.setRoot(createContent());
        });

        waitingBox.getChildren().addAll(waitLabel, hostLabel, cancelBtn);
        center.getChildren().add(2, waitingBox);

        // Lancer le broadcast périodique pour que les nouveaux arrivants voient la partie
        broadcastTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            wsClient.send("CREATE_GAME " + myCreatedSeed);
        }));
        broadcastTimeline.setCycleCount(Timeline.INDEFINITE);
        broadcastTimeline.play();
        
        // Premier envoi immédiat
        wsClient.send("CREATE_GAME " + myCreatedSeed);
    }

    private void updateGameListUI() {
        if (gameListBox == null) return;
        gameListBox.getChildren().clear();

        if (availableGames.isEmpty()) {
            Label noGames = new Label("Aucune partie détectée sur le réseau...");
            noGames.setStyle("-fx-text-fill: #666680; -fx-font-size: 14;");
            gameListBox.getChildren().add(noGames);
            return;
        }

        for (Map.Entry<String, Long> entry : availableGames.entrySet()) {
            String hostPseudo = entry.getKey();
            long seed = entry.getValue();

            HBox card = new HBox(15);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setPadding(new Insets(12, 20, 12, 20));
            card.setStyle("-fx-background-color: #16213e; -fx-background-radius: 10; " +
                    "-fx-border-color: #0f3460; -fx-border-radius: 10; -fx-border-width: 1; -fx-cursor: hand;");

            Circle dot = new Circle(6, Color.web("#e94560"));

            Label hostLabel = new Label("Partie de " + hostPseudo);
            hostLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Button joinBtn = new Button("Rejoindre");
            joinBtn.setStyle("-fx-background-color: #e94560; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-background-radius: 8; -fx-padding: 8 20; -fx-cursor: hand;");

            joinBtn.setOnAction(e -> {
                wsClient.send("JOIN_GAME " + hostPseudo);
                // Le créateur recevra le message et lancera la partie, 
                // mais le client qui rejoint peut aussi lancer directement
                launchGame(0, seed, hostPseudo, myPseudo, 1);
            });

            card.getChildren().addAll(dot, hostLabel, sp, joinBtn);
            gameListBox.getChildren().add(card);
        }
    }

    private void launchGame(int partieId, long seed, String player1Pseudo, String player2Pseudo, int myPlayerIndex) {
        cleanup(); // Arrêter le broadcast et autres tâches du lobby
        // Préparer le jeu
        domain.Game game = new domain.Game();
        game.addPlayer(player1Pseudo, "RED");
        game.addPlayer(player2Pseudo, "BLUE");
        game.start(seed);

        // Utiliser le nouveau contrôleur WebSocket
        String opponentPseudo = (myPlayerIndex == 0) ? player2Pseudo : player1Pseudo;
        ReflectorGameController controller = new ReflectorGameController(game, wsClient, myPseudo, opponentPseudo, myPlayerIndex);

        ui.GameView gameView = new ui.GameView(
            () -> {
                cleanup();
                scene.setRoot(new LobbyView(myPseudo, myUserId, onBack, scene).createContent());
            },
            scene,
            player1Pseudo,
            player2Pseudo,
            myPlayerIndex,
            game,
            controller
        );
        scene.setRoot(gameView.createContent());
    }

    private void stopBroadcast() {
        if (broadcastTimeline != null) {
            broadcastTimeline.stop();
            broadcastTimeline = null;
        }
    }

    private void cleanup() {
        stopBroadcast();
        // Ne pas déconnecter le wsClient ici si on passe à la vue de jeu
        // car le ReflectorGameController en a besoin.
    }
}

