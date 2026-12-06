package ui;

import domain.Board;
import domain.Game;
import domain.Position;
import javafx.application.Platform;

/**
 * Implémentation du GameController qui communique via le Réflecteur officiel (WebSocket).
 */
public class ReflectorGameController implements GameController {

    private final Game game;
    private final ReflectorClient wsClient;
    private final String myPseudo;
    private final String opponentPseudo;
    private final int myPlayerIndex;

    private Runnable onOpponentMoved;
    private Runnable onGameFinished;

    public ReflectorGameController(Game game, ReflectorClient wsClient, String myPseudo, String opponentPseudo, int myPlayerIndex) {
        this.game = game;
        this.wsClient = wsClient;
        this.myPseudo = myPseudo;
        this.opponentPseudo = opponentPseudo;
        this.myPlayerIndex = myPlayerIndex;

        // Attacher le callback de réception des messages
        this.wsClient.setOnMessageReceived(this::handleIncomingMessage);
    }

    private void handleIncomingMessage(String message) {
        // Ignorer les messages de connexion/déconnexion s'ils ne portent pas sur un coup
        if (message == null || message.trim().isEmpty()) return;

        Platform.runLater(() -> {
            String[] parts = message.split(" ");
            if (parts.length < 2) return;

            String sender = parts[0];
            String action = parts[1];

            System.out.println("[Reflector] Message reçu de " + sender + ": " + action);

            // Ne pas écouter ses propres coups
            if (sender.equals(myPseudo)) return;
            // Ne pas écouter les coups non plus si ce ne sont pas ceux de l'adversaire (au cas où d'autres joueurs sont sur le hub)
            if (!sender.equals(opponentPseudo)) return;

            switch (action) {
                case "PLACE_TILE" -> {
                    if (parts.length >= 5) {
                        int x = Integer.parseInt(parts[2]);
                        int y = Integer.parseInt(parts[3]);
                        int rot = Integer.parseInt(parts[4]);

                        for (int r = 0; r < rot; r++) {
                            game.rotateCurrentTile();
                        }
                        game.placeCurrentTile(new Position(x, y));
                        notifyOpponentMoved();
                    }
                }
                case "PLACE_MEEPLE" -> {
                    if (parts.length >= 4) {
                        String dirStr = parts[2];
                        String typeStr = parts[3];
                        // Rechercher le placement correspondant
                        for (Board.MeeplePlacement mp : game.getValidMeeplePlacements()) {
                            // dir peut être null pour une abbaye
                            String mpDirName = (mp.direction == null) ? "null" : mp.direction.name();
                            String mpTypeName = (mp.type == null) ? "null" : mp.type.name();

                            if (mpDirName.equals(dirStr) && mpTypeName.equals(typeStr)) {
                                game.placeMeeple(mp);
                                notifyOpponentMoved();
                                break;
                            }
                        }
                    }
                }
                case "SKIP_MEEPLE" -> {
                    game.skipMeeple();
                    notifyOpponentMoved();
                }
            }
        });
    }

    private void notifyOpponentMoved() {
        if (onOpponentMoved != null) {
            onOpponentMoved.run();
        }
        if (game.getState() == Game.GameState.FINISHED && onGameFinished != null) {
            onGameFinished.run();
        }
    }

    @Override
    public boolean isMyTurn() {
        return game.getCurrentPlayerIndex() == myPlayerIndex;
    }

    @Override
    public void setOnOpponentMoved(Runnable callback) {
        this.onOpponentMoved = callback;
    }

    @Override
    public void setOnGameFinished(Runnable callback) {
        this.onGameFinished = callback;
    }

    @Override
    public void startPolling() {
        // Pas de polling nécessaire, écoute passive via WebSocket
    }

    @Override
    public void stopPolling() {
        // Rien à faire
    }

    @Override
    public void recordTilePlacement(Position pos, int rotations) {
        String msg = String.format("PLACE_TILE %d %d %d", pos.getX(), pos.getY(), rotations);
        System.out.println("[Reflector] Envoi: " + msg);
        wsClient.send(msg);
    }

    @Override
    public void recordMeeplePlacement(Board.MeeplePlacement meeple) {
        String dirName = (meeple.direction == null) ? "null" : meeple.direction.name();
        String typeName = (meeple.type == null) ? "null" : meeple.type.name();
        String msg = String.format("PLACE_MEEPLE %s %s", dirName, typeName);
        System.out.println("[Reflector] Envoi: " + msg);
        wsClient.send(msg);
    }

    @Override
    public void recordSkipMeeple() {
        System.out.println("[Reflector] Envoi: SKIP_MEEPLE");
        wsClient.send("SKIP_MEEPLE");
    }

    @Override
    public void syncLastCoupId() {
        // Non utilisé pour le Reflector
    }
}
