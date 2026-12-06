import domain.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import ui.GameController;

import java.util.List;

/**
 * Contrôleur multijoueur: synchronise l'état du jeu local avec la DB.
 * - Mon tour: j'enregistre mes coups dans la DB
 * - Tour adverse: je poll la DB toutes les 500ms pour récupérer les coups
 */
public class MultiplayerGameController implements GameController {

    private final Game game;
    private final int partieId;
    private final String myPseudo;
    private final int myPlayerIndex;
    private int lastCoupId = 0;
    private Timeline pollingTimeline;
    private Runnable onOpponentMoved;
    private Runnable onGameFinished;

    public MultiplayerGameController(Game game, int partieId, String myPseudo, int myPlayerIndex) {
        this.game = game;
        this.partieId = partieId;
        this.myPseudo = myPseudo;
        this.myPlayerIndex = myPlayerIndex;
    }

    @Override
    public void setOnOpponentMoved(Runnable callback) {
        this.onOpponentMoved = callback;
    }

    @Override
    public void setOnGameFinished(Runnable callback) {
        this.onGameFinished = callback;
    }

    /**
     * Démarre le polling pour les coups adverses.
     */
    @Override
    public void startPolling() {
        pollingTimeline = new Timeline(new KeyFrame(Duration.millis(500), e -> {
            pollForMoves();
        }));
        pollingTimeline.setCycleCount(Timeline.INDEFINITE);
        pollingTimeline.play();
    }

    @Override
    public void stopPolling() {
        if (pollingTimeline != null) {
            pollingTimeline.stop();
            pollingTimeline = null;
        }
    }

    /**
     * Vérifie si c'est mon tour.
     */
    @Override
    public boolean isMyTurn() {
        return game.getCurrentPlayerIndex() == myPlayerIndex
                && game.getState() == Game.GameState.IN_PROGRESS;
    }

    // === Enregistrement de MES coups ===

    /**
     * Enregistre un placement de tuile (mon coup).
     */
    @Override
    public void recordTilePlacement(Position pos, int rotations) {
        Tile tile = game.getCurrentTile();
        String tileDesc = tile != null ? tile.getDescription() : "";
        LobbyService.recordMove(partieId, myPseudo, "PLACE_TILE",
                tileDesc, pos.getX(), pos.getY(), null, null, rotations);
    }

    /**
     * Enregistre un placement de meeple (mon coup).
     */
    @Override
    public void recordMeeplePlacement(Board.MeeplePlacement placement) {
        String dir = placement.direction != null ? placement.direction.name() : "CENTER";
        String type = placement.type != null ? placement.type.name() : "ABBEY";
        LobbyService.recordMove(partieId, myPseudo, "PLACE_MEEPLE",
                null, 0, 0, dir, type, 0);
    }

    @Override
    public void recordSkipMeeple() {
        LobbyService.recordMove(partieId, myPseudo, "SKIP_MEEPLE",
                null, 0, 0, null, null, 0);
    }

    // === Polling et application des coups adverses ===

    private void pollForMoves() {
        if (isMyTurn()) return; // Pas besoin de poll si c'est mon tour

        List<LobbyService.Coup> newMoves = LobbyService.getMovesAfter(partieId, lastCoupId);

        for (LobbyService.Coup coup : newMoves) {
            // Ignorer mes propres coups
            if (coup.joueurPseudo.equals(myPseudo)) {
                lastCoupId = coup.id;
                continue;
            }

            System.out.println("[Multi] Coup adverse reçu: " + coup.typeCoup + " (id=" + coup.id + ")");

            switch (coup.typeCoup) {
                case "PLACE_TILE" -> {
                    // Appliquer les rotations nécessaires
                    for (int r = 0; r < coup.rotation; r++) {
                        game.rotateCurrentTile();
                    }
                    Position pos = new Position(coup.posX, coup.posY);
                    game.placeCurrentTile(pos);
                }
                case "PLACE_MEEPLE" -> {
                    if (coup.meepleDirection != null && coup.meepleType != null) {
                        Direction dir = "CENTER".equals(coup.meepleDirection) ? null :
                                Direction.valueOf(coup.meepleDirection);
                        TerrainType type = "ABBEY".equals(coup.meepleType) ? null :
                                TerrainType.valueOf(coup.meepleType);

                        // Trouver le placement correspondant
                        List<Board.MeeplePlacement> valid = game.getValidMeeplePlacements();
                        for (Board.MeeplePlacement mp : valid) {
                            boolean dirMatch = (dir == null && mp.direction == null) ||
                                    (dir != null && dir.equals(mp.direction));
                            boolean typeMatch = (type == null && mp.type == null) ||
                                    (type != null && type.equals(mp.type));
                            if (dirMatch && typeMatch) {
                                game.placeMeeple(mp);
                                break;
                            }
                        }
                    }
                }
                case "SKIP_MEEPLE" -> {
                    game.skipMeeple();
                }
            }

            lastCoupId = coup.id;
        }

        if (!newMoves.isEmpty()) {
            Platform.runLater(() -> {
                if (onOpponentMoved != null) {
                    onOpponentMoved.run();
                }
                if (game.getState() == Game.GameState.FINISHED && onGameFinished != null) {
                    onGameFinished.run();
                }
            });
        }
    }

    /**
     * Met à jour le lastCoupId après avoir enregistré un coup local.
     * Appelé depuis la vue de jeu pour éviter que mes propres coups soient re-polled.
     */
    @Override
    public void syncLastCoupId() {
        List<LobbyService.Coup> all = LobbyService.getMovesAfter(partieId, lastCoupId);
        if (!all.isEmpty()) {
            lastCoupId = all.get(all.size() - 1).id;
        }
    }

    public int getPartieId() {
        return partieId;
    }
}
