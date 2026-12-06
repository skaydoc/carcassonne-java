package ui;

import domain.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;

/**
 * Canvas JavaFX affichant le plateau Carcassonne pendant une vraie partie.
 * 
 * Flux de jeu:
 * 1. Phase PLACE_TILE: positions valides surlignées, ghost tile suit la souris,
 *    [R] pour tourner, clic gauche sur position valide pour placer
 * 2. Phase PLACE_MEEPLE: spots de meeple affichés sur la tuile posée,
 *    clic gauche pour placer, [Espace] pour passer
 */
public class BoardPanel extends Canvas {

    private Game game;

    // Parametres de vue
    private double zoom = 1.0;
    private double offsetX = 0;
    private double offsetY = 0;
    private boolean centered = false;

    // Position de la souris (pour le ghost tile)
    private double mouseX, mouseY;
    private boolean mouseOnCanvas = false;

    // Drag du plateau (clic droit ou clic gauche hors position valide)
    private double lastDragX, lastDragY;
    private boolean draggingBoard = false;

    // Mode placement de meeple
    private boolean meepleModeActive = false;
    private List<Board.MeeplePlacement> validMeeplePlacements = new ArrayList<>();

    // Callback pour notifier le BoardViewer d'un changement d'état
    private Runnable onGameStateChanged;

    public BoardPanel(Game game, double width, double height) {
        super(width, height);
        this.game = game;
        setFocusTraversable(true);
        setupMouseHandlers();
        setupKeyHandlers();
        draw();
    }

    public void setOnGameStateChanged(Runnable callback) {
        this.onGameStateChanged = callback;
    }

    private void notifyStateChanged() {
        if (onGameStateChanged != null) {
            onGameStateChanged.run();
        }
    }

    private void setupKeyHandlers() {
        setOnKeyPressed((KeyEvent e) -> {
            switch (e.getCode()) {
                case R -> {
                    if (!meepleModeActive && game.getState() == Game.GameState.IN_PROGRESS
                            && game.getTurnPhase() == Game.TurnPhase.PLACE_TILE) {
                        game.rotateCurrentTile();
                        notifyStateChanged();
                        draw();
                    }
                }
                case SPACE, ESCAPE -> {
                    if (meepleModeActive) {
                        meepleModeActive = false;
                        validMeeplePlacements.clear();
                        game.skipMeeple();
                        notifyStateChanged();
                        draw();
                    }
                }
                default -> {}
            }
        });
    }

    private void setupMouseHandlers() {
        // Zoom avec molette
        setOnScroll((ScrollEvent e) -> {
            double oldZoom = zoom;
            if (e.getDeltaY() > 0) {
                zoom = Math.min(3.0, zoom * 1.15);
            } else {
                zoom = Math.max(0.3, zoom / 1.15);
            }
            double mx = e.getX();
            double my = e.getY();
            offsetX = mx - (mx - offsetX) * (zoom / oldZoom);
            offsetY = my - (my - offsetY) * (zoom / oldZoom);
            draw();
        });

        // Suivi de la souris pour le ghost tile
        setOnMouseMoved((MouseEvent e) -> {
            mouseX = e.getX();
            mouseY = e.getY();
            mouseOnCanvas = true;
            if (!meepleModeActive && game.getState() == Game.GameState.IN_PROGRESS
                    && game.getTurnPhase() == Game.TurnPhase.PLACE_TILE) {
                draw();
            }
        });

        setOnMouseExited((MouseEvent e) -> {
            mouseOnCanvas = false;
            draw();
        });

        setOnMouseEntered((MouseEvent e) -> {
            mouseOnCanvas = true;
        });

        setOnMousePressed((MouseEvent e) -> {
            requestFocus();
            double mx = e.getX();
            double my = e.getY();

            // Mode Meeple: clic gauche pour placer ou passer
            if (meepleModeActive) {
                if (e.getButton() == MouseButton.PRIMARY) {
                    Board.MeeplePlacement clicked = findClickedMeeplePlacement(mx, my);
                    if (clicked != null) {
                        game.placeMeeple(clicked);
                    } else {
                        // Clic hors des spots = passer
                        game.skipMeeple();
                    }
                } else {
                    // Clic droit = passer aussi
                    game.skipMeeple();
                }
                meepleModeActive = false;
                validMeeplePlacements.clear();
                notifyStateChanged();
                draw();
                return;
            }

            // Phase PLACE_TILE: clic gauche pour placer
            if (e.getButton() == MouseButton.PRIMARY
                    && game.getState() == Game.GameState.IN_PROGRESS
                    && game.getTurnPhase() == Game.TurnPhase.PLACE_TILE) {

                double tileSize = TileRenderer.TILE_SIZE * zoom;
                int gridX = (int) Math.floor((mx - offsetX) / tileSize);
                int gridY = (int) -Math.floor((my - offsetY) / tileSize);
                Position clickedPos = new Position(gridX, gridY);

                if (game.placeCurrentTile(clickedPos)) {
                    // Tuile placée -> mode meeple
                    validMeeplePlacements = game.getValidMeeplePlacements();
                    if (!validMeeplePlacements.isEmpty()) {
                        meepleModeActive = true;
                    } else {
                        // Pas de placement de meeple possible -> fin du tour
                        game.skipMeeple();
                    }
                    notifyStateChanged();
                    draw();
                    return;
                }
            }

            // Sinon: drag du plateau (clic droit ou clic gauche sur position invalide)
            lastDragX = mx;
            lastDragY = my;
            draggingBoard = true;
        });

        setOnMouseDragged((MouseEvent e) -> {
            if (draggingBoard) {
                offsetX += e.getX() - lastDragX;
                offsetY += e.getY() - lastDragY;
                lastDragX = e.getX();
                lastDragY = e.getY();
                draw();
            }
            mouseX = e.getX();
            mouseY = e.getY();
        });

        setOnMouseReleased((MouseEvent e) -> {
            draggingBoard = false;
        });
    }

    private Board.MeeplePlacement findClickedMeeplePlacement(double mx, double my) {
        if (validMeeplePlacements.isEmpty()) return null;
        Position lastPos = game.getBoard().getLastPlacedPosition();
        if (lastPos == null) return null;

        double tileSize = TileRenderer.TILE_SIZE * zoom;
        double px = offsetX + lastPos.getX() * tileSize;
        double py = offsetY - lastPos.getY() * tileSize;
        double cx = px + tileSize / 2;
        double cy = py + tileSize / 2;

        double hitRadius = tileSize * 0.18;

        for (Board.MeeplePlacement mp : validMeeplePlacements) {
            double spotX = cx, spotY = cy;
            if (mp.direction != null) {
                switch (mp.direction) {
                    case NORTH -> spotY -= tileSize * 0.35;
                    case SOUTH -> spotY += tileSize * 0.35;
                    case EAST -> spotX += tileSize * 0.35;
                    case WEST -> spotX -= tileSize * 0.35;
                }
            }
            if (Math.hypot(mx - spotX, my - spotY) < hitRadius) {
                return mp;
            }
        }
        return null;
    }

    public void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Fond
        gc.setFill(Color.rgb(235, 230, 220));
        gc.fillRect(0, 0, w, h);

        Board board = game.getBoard();
        if (board == null || board.getTileCount() == 0) {
            gc.setFill(Color.GRAY);
            gc.setFont(Font.font("SansSerif", 16));
            gc.fillText("En attente...", w / 2 - 40, h / 2);
            return;
        }

        // Limites du plateau
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        for (Position pos : board.getOccupiedPositions()) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            maxY = Math.max(maxY, pos.getY());
        }

        double tileSize = TileRenderer.TILE_SIZE * zoom;

        // Centrage auto au premier affichage
        if (!centered) {
            double boardW = (maxX - minX + 1) * tileSize;
            double boardH = (maxY - minY + 1) * tileSize;
            offsetX = (w - boardW) / 2 - minX * tileSize;
            offsetY = (h - boardH) / 2 + maxY * tileSize;
            centered = true;
        }

        // Positions valides surlignées (phase PLACE_TILE)
        boolean isPlacingTile = !meepleModeActive
                && game.getState() == Game.GameState.IN_PROGRESS
                && game.getTurnPhase() == Game.TurnPhase.PLACE_TILE
                && game.getCurrentTile() != null;

        List<Position> validPositions = isPlacingTile ? game.getValidPositions() : List.of();

        if (isPlacingTile) {
            gc.setGlobalAlpha(0.2);
            gc.setFill(Color.YELLOW);
            for (Position p : validPositions) {
                double px = offsetX + p.getX() * tileSize;
                double py = offsetY - p.getY() * tileSize;
                gc.fillRect(px, py, tileSize, tileSize);
            }
            gc.setGlobalAlpha(1.0);
        }

        // Dessiner les tuiles
        for (Position pos : board.getOccupiedPositions()) {
            Tile tile = board.getTileAt(pos);
            if (tile == null) continue;

            double px = offsetX + pos.getX() * tileSize;
            double py = offsetY - pos.getY() * tileSize;

            gc.save();
            gc.translate(px, py);
            gc.scale(zoom, zoom);
            TileRenderer.drawTile(gc, tile, 0, 0);
            gc.restore();

            // Coordonnees
            gc.setFill(Color.rgb(80, 80, 80, 0.7));
            gc.setFont(Font.font("SansSerif", Math.max(8, 9 * zoom)));
            gc.fillText("(" + pos.getX() + "," + pos.getY() + ")", px + 2, py + tileSize - 3);
        }

        // Dessiner les meeples places
        for (Meeple m : board.getMeeples()) {
            Position pos = m.getPosition();
            double px = offsetX + pos.getX() * tileSize;
            double py = offsetY - pos.getY() * tileSize;

            gc.save();
            gc.translate(px, py);
            gc.scale(zoom, zoom);
            TileRenderer.drawMeeple(gc, m, 0, 0);
            gc.restore();
        }

        // Ghost tile (phase PLACE_TILE, souris sur le canvas)
        if (isPlacingTile && mouseOnCanvas) {
            int gridX = (int) Math.floor((mouseX - offsetX) / tileSize);
            int gridY = (int) -Math.floor((mouseY - offsetY) / tileSize);
            Position hoverPos = new Position(gridX, gridY);

            double hoverPx = offsetX + gridX * tileSize;
            double hoverPy = offsetY - gridY * tileSize;

            boolean valid = board.canPlaceTile(game.getCurrentTile(), hoverPos);

            // Fond coloré
            gc.setGlobalAlpha(0.3);
            gc.setFill(valid ? Color.LIGHTGREEN : Color.rgb(255, 100, 100));
            gc.fillRect(hoverPx, hoverPy, tileSize, tileSize);
            gc.setGlobalAlpha(1.0);

            // Dessiner la ghost tile
            gc.save();
            gc.translate(hoverPx, hoverPy);
            gc.scale(zoom, zoom);
            gc.setGlobalAlpha(0.6);
            TileRenderer.drawTile(gc, game.getCurrentTile(), 0, 0);
            gc.restore();
            gc.setGlobalAlpha(1.0);
        }

        // Mode Meeple: spots sur la tuile posée
        if (meepleModeActive) {
            drawMeeplePlacementOptions(gc, tileSize);
        }

        // Barre d'info en bas
        drawInfoBar(gc, w, h);
    }

    private void drawMeeplePlacementOptions(GraphicsContext gc, double tileSize) {
        Position lastPos = game.getBoard().getLastPlacedPosition();
        if (lastPos == null) return;

        double px = offsetX + lastPos.getX() * tileSize;
        double py = offsetY - lastPos.getY() * tileSize;
        double cx = px + tileSize / 2;
        double cy = py + tileSize / 2;

        // Surbrillance de la tuile
        gc.setGlobalAlpha(0.15);
        gc.setFill(Color.CYAN);
        gc.fillRect(px, py, tileSize, tileSize);
        gc.setGlobalAlpha(1.0);

        // Couleur du joueur pour les spots
        Player current = game.getCurrentPlayer();
        Color playerColor = TileRenderer.getPlayerColor(current != null ? current.getColorName() : "BLUE");

        double spotRadius = tileSize * 0.14;

        for (Board.MeeplePlacement mp : validMeeplePlacements) {
            double spotX = cx, spotY = cy;
            if (mp.direction != null) {
                switch (mp.direction) {
                    case NORTH -> spotY -= tileSize * 0.35;
                    case SOUTH -> spotY += tileSize * 0.35;
                    case EAST -> spotX += tileSize * 0.35;
                    case WEST -> spotX -= tileSize * 0.35;
                }
            }

            // Couleur selon le type de feature
            String label;
            if (mp.type == null) {
                label = "M"; // Moine
            } else if (mp.type.isCity()) {
                label = "C"; // Chevalier
            } else if (mp.type == TerrainType.ROAD) {
                label = "V"; // Voleur
            } else {
                label = "P"; // Paysan
            }

            // Cercle
            gc.setGlobalAlpha(0.8);
            gc.setFill(playerColor);
            gc.fillOval(spotX - spotRadius, spotY - spotRadius, spotRadius * 2, spotRadius * 2);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2.0 * zoom);
            gc.strokeOval(spotX - spotRadius, spotY - spotRadius, spotRadius * 2, spotRadius * 2);
            gc.setGlobalAlpha(1.0);

            // Lettre
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("SansSerif", Math.max(9, 11 * zoom)));
            gc.fillText(label, spotX - 4 * zoom, spotY + 4 * zoom);
        }

        // Indication
        gc.setFill(Color.rgb(255, 255, 255, 0.9));
        gc.setFont(Font.font("SansSerif", Math.max(10, 12 * zoom)));
        gc.fillText("Cliquer pour meeple | [Espace] passer", px, py - 5);
    }

    private void drawInfoBar(GraphicsContext gc, double w, double h) {
        gc.setGlobalAlpha(1.0);
        gc.setFill(Color.rgb(40, 40, 40, 0.85));
        gc.fillRect(0, h - 28, w, 28);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("SansSerif", 11));

        String modeInfo;
        if (game.getState() == Game.GameState.FINISHED) {
            modeInfo = "PARTIE TERMINEE";
        } else if (meepleModeActive) {
            modeInfo = "MEEPLE - Cliquer sur un spot ou [Espace] passer";
        } else if (game.getTurnPhase() == Game.TurnPhase.PLACE_TILE) {
            modeInfo = "PLACEMENT - [R] tourner | Clic gauche pour poser | Clic droit/drag pour deplacer la vue";
        } else {
            modeInfo = "";
        }

        gc.fillText(String.format("Zoom: %.0f%% | %s", zoom * 100, modeInfo), 10, h - 9);
    }

    public void setGame(Game game) {
        this.game = game;
        centered = false;
        meepleModeActive = false;
        validMeeplePlacements.clear();
        draw();
    }

    public void centerView() {
        centered = false;
        draw();
    }
}
