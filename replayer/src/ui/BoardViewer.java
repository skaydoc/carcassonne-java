package ui;

import domain.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Fenetre principale pour une partie Carcassonne a 2 joueurs.
 *
 * Compilation:
 * javac --module-path replayer/lib/javafx-sdk-22.0.2/lib --add-modules
 * javafx.controls -encoding UTF-8 -d out replayer/src/domain/*.java
 * replayer/src/ui/*.java
 *
 * Execution:
 * java --module-path replayer/lib/javafx-sdk-22.0.2/lib --add-modules
 * javafx.controls -cp out ui.BoardViewer
 */
public class BoardViewer extends Application {

    private Game game;
    private BoardPanel boardPanel;

    // Panneau lateral
    private Canvas tilePreview;
    private Label edgeInfoLabel;
    private Label currentPlayerLabel;
    private Label turnPhaseLabel;
    private Label remainingTilesLabel;
    private VBox player1Box;
    private VBox player2Box;
    private Label player1Score;
    private Label player2Score;
    private Label player1Meeples;
    private Label player2Meeples;
    private TextArea gameLog;

    @Override
    public void start(Stage stage) {
        // Creer la partie
        game = new Game();
        game.addPlayer("Joueur 1", "RED");
        game.addPlayer("Joueur 2", "BLUE");
        game.start();

        // Layout principal
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2b2b2b;");

        // Barre d'outils en haut
        root.setTop(createToolBar());

        // Canvas central (plateau)
        boardPanel = new BoardPanel(game, 750, 600);
        boardPanel.setOnGameStateChanged(this::updateUI);
        StackPane canvasWrapper = new StackPane(boardPanel);
        canvasWrapper.setStyle("-fx-background-color: #ebe6dc;");
        root.setCenter(canvasWrapper);

        // Panneau lateral droit
        root.setRight(createSidePanel());

        Scene scene = new Scene(root, 1050, 700);
        stage.setTitle("Carcassonne - Partie 2 Joueurs");
        stage.setScene(scene);
        stage.show();

        // Redimensionner le canvas avec la fenetre
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            boardPanel.setWidth(newVal.doubleValue() - 260);
            boardPanel.draw();
        });
        scene.heightProperty().addListener((obs, oldVal, newVal) -> {
            boardPanel.setHeight(newVal.doubleValue() - 50);
            boardPanel.draw();
        });

        updateUI();
    }

    private ToolBar createToolBar() {
        Label title = new Label("Carcassonne");
        title.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
        title.setStyle("-fx-text-fill: white;");

        Button centerBtn = new Button("Centrer");
        centerBtn.setOnAction(e -> boardPanel.centerView());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ToolBar toolbar = new ToolBar(title, new Separator(), centerBtn, spacer);
        toolbar.setStyle("-fx-background-color: #3c3f41; -fx-padding: 6 12;");
        return toolbar;
    }

    private VBox createSidePanel() {
        VBox sidePanel = new VBox(10);
        sidePanel.setPadding(new Insets(10));
        sidePanel.setPrefWidth(260);
        sidePanel.setStyle("-fx-background-color: #3c3f41;");

        // === Info du tour ===
        currentPlayerLabel = new Label();
        currentPlayerLabel.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        currentPlayerLabel.setStyle("-fx-text-fill: white;");

        turnPhaseLabel = new Label();
        turnPhaseLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");

        remainingTilesLabel = new Label();
        remainingTilesLabel.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 11;");

        // === Preview de la tuile ===
        Label previewTitle = new Label("Tuile a placer:");
        previewTitle.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");

        tilePreview = new Canvas(120, 120);
        tilePreview.setStyle("-fx-border-color: #666;");

        edgeInfoLabel = new Label();
        edgeInfoLabel.setStyle("-fx-text-fill: #dddddd; -fx-font-size: 10;");
        edgeInfoLabel.setWrapText(true);

        Button rotateBtn = new Button("Tourner [R]");
        rotateBtn.setMaxWidth(Double.MAX_VALUE);
        rotateBtn.setOnAction(e -> {
            game.rotateCurrentTile();
            boardPanel.requestFocus();
            updateUI();
            boardPanel.draw();
        });

        VBox previewBox = new VBox(5, previewTitle, tilePreview, edgeInfoLabel, rotateBtn);
        previewBox.setAlignment(Pos.CENTER);

        // === Séparateur ===
        Separator sep1 = new Separator();

        // === Joueurs ===
        player1Score = new Label("Score: 0");
        player1Score.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        player1Meeples = new Label("Meeples: 7/7");
        player1Meeples.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");
        player1Box = createPlayerBox(game.getPlayers().get(0), player1Score, player1Meeples);

        player2Score = new Label("Score: 0");
        player2Score.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        player2Meeples = new Label("Meeples: 7/7");
        player2Meeples.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");
        player2Box = createPlayerBox(game.getPlayers().get(1), player2Score, player2Meeples);

        Separator sep2 = new Separator();

        // === Log ===
        Label logTitle = new Label("Historique:");
        logTitle.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");

        gameLog = new TextArea();
        gameLog.setEditable(false);
        gameLog.setPrefRowCount(8);
        gameLog.setWrapText(true);
        gameLog.setStyle("-fx-control-inner-background: #2b2b2b; -fx-text-fill: #dddddd; -fx-font-size: 11;");
        VBox.setVgrow(gameLog, Priority.ALWAYS);

        sidePanel.getChildren().addAll(
                currentPlayerLabel, turnPhaseLabel, remainingTilesLabel,
                new Separator(),
                previewBox,
                sep1,
                player1Box, player2Box,
                sep2,
                logTitle, gameLog
        );

        return sidePanel;
    }

    private VBox createPlayerBox(Player player, Label scoreLabel, Label meeplesLabel) {
        Circle colorDot = new Circle(8, TileRenderer.getPlayerColor(player.getColorName()));
        colorDot.setStroke(Color.WHITE);
        colorDot.setStrokeWidth(1);

        VBox info = new VBox(2, scoreLabel, meeplesLabel);

        Label nameLabel = new Label(player.getName());
        nameLabel.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        nameLabel.setStyle("-fx-text-fill: white;");

        HBox header = new HBox(8, colorDot, info);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(4, header);
        box.setPadding(new Insets(6));
        box.setStyle("-fx-background-color: #444; -fx-background-radius: 4;");

        VBox fullBox = new VBox(2, nameLabel, box);
        return fullBox;
    }

    private void updateUI() {
        // Joueur actuel
        Player current = game.getCurrentPlayer();
        if (current != null) {
            Color pColor = TileRenderer.getPlayerColor(current.getColorName());
            String hexColor = String.format("#%02x%02x%02x",
                    (int)(pColor.getRed()*255), (int)(pColor.getGreen()*255), (int)(pColor.getBlue()*255));
            currentPlayerLabel.setText("Tour: " + current.getName());
            currentPlayerLabel.setStyle("-fx-text-fill: " + hexColor + "; -fx-font-weight: bold; -fx-font-size: 14;");
        }

        // Phase
        if (game.getState() == Game.GameState.FINISHED) {
            turnPhaseLabel.setText("PARTIE TERMINEE !");
            turnPhaseLabel.setStyle("-fx-text-fill: #ffcc00; -fx-font-size: 12; -fx-font-weight: bold;");
        } else if (game.getTurnPhase() == Game.TurnPhase.PLACE_TILE) {
            turnPhaseLabel.setText("Phase: Placer la tuile");
            turnPhaseLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");
        } else {
            turnPhaseLabel.setText("Phase: Placer un meeple (optionnel)");
            turnPhaseLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 11;");
        }

        // Tuiles restantes
        remainingTilesLabel.setText("Pioche: " + game.getRemainingTiles() + " tuiles restantes");

        // Preview tuile
        drawTilePreview();

        // Scores
        Player p1 = game.getPlayers().get(0);
        Player p2 = game.getPlayers().get(1);
        player1Score.setText("Score: " + p1.getScore());
        player1Meeples.setText("Meeples: " + p1.getAvailableMeepleCount() + "/" + Player.INITIAL_MEEPLES);
        player2Score.setText("Score: " + p2.getScore());
        player2Meeples.setText("Meeples: " + p2.getAvailableMeepleCount() + "/" + Player.INITIAL_MEEPLES);

        // Highlight joueur actuel
        if (current == p1) {
            player1Box.setStyle("-fx-border-color: " + colorToHex(TileRenderer.getPlayerColor(p1.getColorName())) +
                    "; -fx-border-width: 2; -fx-border-radius: 4;");
            player2Box.setStyle("");
        } else if (current == p2) {
            player2Box.setStyle("-fx-border-color: " + colorToHex(TileRenderer.getPlayerColor(p2.getColorName())) +
                    "; -fx-border-width: 2; -fx-border-radius: 4;");
            player1Box.setStyle("");
        }

        // Log de scoring
        if (!game.getScoreLog().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String line : game.getScoreLog()) {
                sb.append(line).append("\n");
            }
            gameLog.appendText(sb.toString());
        }
    }

    private String terrainName(TerrainType t) {
        if (t == null) return "?";
        return switch (t) {
            case CITY, CITY_SHIELD -> "Ville";
            case FIELD -> "Champ";
            case ROAD -> "Route";
            case RIVER -> "Riviere";
        };
    }

    private void drawTilePreview() {
        GraphicsContext gc = tilePreview.getGraphicsContext2D();
        gc.setFill(Color.rgb(60, 60, 60));
        gc.fillRect(0, 0, 120, 120);

        Tile tile = game.getCurrentTile();
        if (tile != null && game.getState() == Game.GameState.IN_PROGRESS) {
            double scale = 120.0 / TileRenderer.TILE_SIZE;
            gc.save();
            gc.scale(scale, scale);
            TileRenderer.drawTile(gc, tile, 0, 0);
            gc.restore();

            // Indicateurs de bord sur la preview
            gc.setFont(Font.font("SansSerif", 10));
            drawEdgeLabel(gc, tile.getSide(Direction.NORTH), 60, 12, true);
            drawEdgeLabel(gc, tile.getSide(Direction.SOUTH), 60, 116, true);
            drawEdgeLabel(gc, tile.getSide(Direction.WEST), 8, 64, false);
            drawEdgeLabel(gc, tile.getSide(Direction.EAST), 112, 64, false);

            // Texte sous la preview
            edgeInfoLabel.setText(String.format("N:%s  E:%s  S:%s  O:%s",
                    terrainName(tile.getSide(Direction.NORTH)),
                    terrainName(tile.getSide(Direction.EAST)),
                    terrainName(tile.getSide(Direction.SOUTH)),
                    terrainName(tile.getSide(Direction.WEST))));
        } else {
            gc.setFill(Color.rgb(100, 100, 100));
            gc.setFont(Font.font("SansSerif", 12));
            gc.fillText("Aucune", 38, 65);
            edgeInfoLabel.setText("");
        }
    }

    private String colorToHex(Color c) {
        return String.format("#%02x%02x%02x",
                (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255));
    }

    private void drawEdgeLabel(GraphicsContext gc, TerrainType type, double x, double y, boolean horizontal) {
        String label = switch (type) {
            case CITY, CITY_SHIELD -> "V";
            case FIELD -> "C";
            case ROAD -> "R";
            case RIVER -> "~";
        };
        Color bg = TileRenderer.getTerrainColor(type);

        double w = 16, h = 12;
        gc.setFill(bg);
        gc.fillRoundRect(x - w / 2, y - h / 2, w, h, 4, 4);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.8);
        gc.strokeRoundRect(x - w / 2, y - h / 2, w, h, 4, 4);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 9));
        gc.fillText(label, x - 3, y + 3);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
