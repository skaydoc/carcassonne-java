import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Vue du Chat Général — Design premium avec couleurs par rôle.
 * 
 * Couleurs :
 * JOUEUR → Bleu (#4fc3f7)
 * ARBITRE → Or (#ffd700)
 * SPECTATEUR → Vert (#66bb6a)
 * SYSTEM → Gris (#888888)
 */
public class ChatView {

    // Couleurs par rôle
    private static final String COLOR_JOUEUR = "#4fc3f7";
    private static final String COLOR_ARBITRE = "#ffd700";
    private static final String COLOR_SPECTATEUR = "#66bb6a";
    private static final String COLOR_SYSTEM = "#888888";
    private static final String COLOR_MESSAGE = "#e0e0e0";

    private final String pseudo;
    private final String role;
    private final Runnable onBack;

    private ChatClient chatClient;
    private VBox messagesContainer;
    private ScrollPane scrollPane;
    private TextField inputField;

    public ChatView(String pseudo, String role, Runnable onBack) {
        this.pseudo = pseudo;
        this.role = role;
        this.onBack = onBack;
    }

    public Parent createContent() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1a1a2e, #16213e);");

        // ===== TOP: Header =====
        root.setTop(createHeader());

        // ===== CENTER: Messages =====
        root.setCenter(createMessagesArea());

        // ===== BOTTOM: Input =====
        root.setBottom(createInputArea());

        // Démarrer le serveur si nécessaire et se connecter
        ChatServer.startIfNeeded();

        // Petit délai pour que le serveur démarre
        new Thread(() -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                // Ignore
            }
            chatClient = new ChatClient(pseudo, role);
            boolean connected = chatClient.connect(message -> {
                Platform.runLater(() -> addMessage(message));
            });

            if (!connected) {
                Platform.runLater(
                        () -> addSystemMessage("Impossible de se connecter au chat. Relancez l'application."));
            }
        }).start();

        return root;
    }

    // ===================================================================
    // HEADER
    // ===================================================================

    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle(
                "-fx-background-color: rgba(0,0,0,0.4); " +
                        "-fx-border-width: 0 0 1 0; -fx-border-color: rgba(255,255,255,0.1);");

        // Indicateur de statut
        Label statusDot = new Label("●");
        statusDot.setStyle("-fx-text-fill: #66bb6a; -fx-font-size: 14px;");

        Label titleLabel = new Label("Chat Général");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Badge du rôle
        String roleColor = getColorForRole(role);
        Label roleLabel = new Label(pseudo + " [" + role + "]");
        roleLabel.setStyle(
                "-fx-text-fill: " + roleColor + "; -fx-font-size: 13px; -fx-font-weight: bold; " +
                        "-fx-background-color: rgba(255,255,255,0.08); -fx-background-radius: 12; " +
                        "-fx-padding: 4 12;");

        Button backBtn = new Button("Retour");
        backBtn.setStyle(
                "-fx-text-fill: #ff6b6b; -fx-font-size: 13px; -fx-font-weight: bold; " +
                        "-fx-background-color: transparent; -fx-cursor: hand; " +
                        "-fx-border-color: #ff6b6b; -fx-border-radius: 5; -fx-border-width: 1; " +
                        "-fx-padding: 5 15;");
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(
                "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; " +
                        "-fx-background-color: #ff6b6b; -fx-cursor: hand; " +
                        "-fx-border-color: #ff6b6b; -fx-border-radius: 5; -fx-border-width: 1; " +
                        "-fx-padding: 5 15;"));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(
                "-fx-text-fill: #ff6b6b; -fx-font-size: 13px; -fx-font-weight: bold; " +
                        "-fx-background-color: transparent; -fx-cursor: hand; " +
                        "-fx-border-color: #ff6b6b; -fx-border-radius: 5; -fx-border-width: 1; " +
                        "-fx-padding: 5 15;"));
        backBtn.setOnAction(e -> {
            if (chatClient != null) {
                chatClient.disconnect();
            }
            onBack.run();
        });

        header.getChildren().addAll(statusDot, titleLabel, spacer, roleLabel, backBtn);
        return header;
    }

    // ===================================================================
    // ZONE DE MESSAGES
    // ===================================================================

    private ScrollPane createMessagesArea() {
        messagesContainer = new VBox(4);
        messagesContainer.setPadding(new Insets(15, 20, 15, 20));
        messagesContainer.setStyle("-fx-background-color: transparent;");

        // Message de bienvenue
        addSystemMessage("Bienvenue dans le Chat Général, " + pseudo + " !");
        addSystemMessage("Les joueurs s'affichent en bleu, les arbitres en or, les spectateurs en vert.");

        scrollPane = new ScrollPane(messagesContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: transparent; -fx-background-color: transparent; " +
                        "-fx-border-width: 0;");
        // Auto-scroll vers le bas
        messagesContainer.heightProperty().addListener((obs, old, val) -> {
            scrollPane.setVvalue(1.0);
        });

        return scrollPane;
    }

    /**
     * Ajoute un message reçu du serveur (format: PSEUDO||ROLE||MESSAGE).
     */
    private void addMessage(String rawMessage) {
        String[] parts = rawMessage.split("\\|\\|", 3);
        if (parts.length < 3)
            return;

        String senderPseudo = parts[0];
        String senderRole = parts[1];
        String messageText = parts[2];

        if ("SYSTEM".equals(senderRole)) {
            addSystemMessage(messageText);
            return;
        }

        String color = getColorForRole(senderRole);
        String roleTag = getRoleTag(senderRole);

        // Conteneur du message
        HBox messageBox = new HBox(8);
        messageBox.setPadding(new Insets(4, 0, 4, 0));

        // Pseudo + rôle
        Text senderText = new Text(senderPseudo);
        senderText.setStyle("-fx-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 14px;");

        Text roleText = new Text("[" + roleTag + "]");
        roleText.setStyle("-fx-fill: " + color + "; -fx-font-size: 12px;");

        Text separator = new Text(" : ");
        separator.setStyle("-fx-fill: #666; -fx-font-size: 14px;");

        Text msgText = new Text(messageText);
        msgText.setStyle("-fx-fill: " + COLOR_MESSAGE + "; -fx-font-size: 14px;");

        TextFlow flow = new TextFlow(senderText, roleText, separator, msgText);
        flow.setPadding(new Insets(8, 12, 8, 12));
        flow.setStyle(
                "-fx-background-color: rgba(255,255,255,0.04); " +
                        "-fx-background-radius: 8; " +
                        "-fx-border-width: 0 0 0 3; -fx-border-color: " + color + "; " +
                        "-fx-border-radius: 8;");
        flow.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(flow, Priority.ALWAYS);

        messageBox.getChildren().add(flow);
        messagesContainer.getChildren().add(messageBox);
    }

    /**
     * Ajoute un message système (gris, centré).
     */
    private void addSystemMessage(String text) {
        Label msg = new Label("— " + text + " —");
        msg.setStyle(
                "-fx-text-fill: " + COLOR_SYSTEM + "; -fx-font-size: 12px; " +
                        "-fx-font-style: italic; -fx-padding: 5 0;");
        msg.setMaxWidth(Double.MAX_VALUE);
        msg.setAlignment(Pos.CENTER);

        HBox box = new HBox(msg);
        box.setAlignment(Pos.CENTER);
        HBox.setHgrow(msg, Priority.ALWAYS);
        messagesContainer.getChildren().add(box);
    }

    // ===================================================================
    // ZONE DE SAISIE
    // ===================================================================

    private HBox createInputArea() {
        HBox inputArea = new HBox(10);
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setPadding(new Insets(12, 20, 12, 20));
        inputArea.setStyle(
                "-fx-background-color: rgba(0,0,0,0.4); " +
                        "-fx-border-width: 1 0 0 0; -fx-border-color: rgba(255,255,255,0.1);");

        inputField = new TextField();
        inputField.setPromptText("Écrire un message...");
        inputField.setStyle(
                "-fx-background-color: rgba(255,255,255,0.08); " +
                        "-fx-text-fill: white; -fx-prompt-text-fill: #666; " +
                        "-fx-background-radius: 20; -fx-padding: 10 18; " +
                        "-fx-font-size: 14px; -fx-border-width: 0;");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        // Envoyer avec Enter
        inputField.setOnAction(e -> sendCurrentMessage());

        Button sendBtn = new Button("Envoyer");
        String roleColor = getColorForRole(role);
        sendBtn.setStyle(
                "-fx-background-color: " + roleColor + "; -fx-text-fill: #1a1a2e; " +
                        "-fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-background-radius: 20; -fx-padding: 10 25; -fx-cursor: hand;");
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle(
                "-fx-background-color: derive(" + roleColor + ", 20%); -fx-text-fill: #1a1a2e; " +
                        "-fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-background-radius: 20; -fx-padding: 10 25; -fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, " + roleColor + ", 10, 0.3, 0, 0);"));
        sendBtn.setOnMouseExited(e -> sendBtn.setStyle(
                "-fx-background-color: " + roleColor + "; -fx-text-fill: #1a1a2e; " +
                        "-fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-background-radius: 20; -fx-padding: 10 25; -fx-cursor: hand;"));
        sendBtn.setOnAction(e -> sendCurrentMessage());

        inputArea.getChildren().addAll(inputField, sendBtn);
        return inputArea;
    }

    /**
     * Envoie le message actuellement dans le champ de saisie.
     */
    private void sendCurrentMessage() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty())
            return;

        if (chatClient != null && chatClient.isConnected()) {
            chatClient.sendMessage(msg);
            inputField.clear();
            inputField.requestFocus();
        } else {
            addSystemMessage("Non connecté au chat.");
        }
    }

    // ===================================================================
    // HELPERS COULEURS
    // ===================================================================

    /**
     * Retourne la couleur associée à un rôle.
     */
    private String getColorForRole(String role) {
        if (role == null)
            return COLOR_SYSTEM;
        switch (role.toUpperCase()) {
            case "JOUEUR":
                return COLOR_JOUEUR;
            case "ARBITRE":
                return COLOR_ARBITRE;
            case "SPECTATEUR":
                return COLOR_SPECTATEUR;
            default:
                return COLOR_SYSTEM;
        }
    }

    /**
     * Retourne le tag court d'un rôle.
     */
    private String getRoleTag(String role) {
        if (role == null)
            return "???";
        switch (role.toUpperCase()) {
            case "JOUEUR":
                return "Joueur";
            case "ARBITRE":
                return "Arbitre";
            case "SPECTATEUR":
                return "Spectateur";
            default:
                return role;
        }
    }

    /**
     * Déconnecte le client chat (à appeler quand on quitte la vue).
     */
    public void cleanup() {
        if (chatClient != null) {
            chatClient.disconnect();
        }
    }
}
