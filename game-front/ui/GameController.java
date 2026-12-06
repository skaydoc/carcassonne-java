package ui;

import domain.*;

/**
 * Interface pour le contrôle multijoueur utilisée par BoardPanel et GameView.
 * Permet aux classes du package ui de communiquer avec le contrôleur multijoueur
 * sans dépendance directe sur le package par défaut.
 */
public interface GameController {
    boolean isMyTurn();
    void recordTilePlacement(Position pos, int rotations);
    void recordMeeplePlacement(Board.MeeplePlacement placement);
    void recordSkipMeeple();
    void syncLastCoupId();
    void startPolling();
    void stopPolling();
    void setOnOpponentMoved(Runnable callback);
    void setOnGameFinished(Runnable callback);
}
