package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la classe Game.
 */
public class GameTest {

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game();
        game.addPlayer("Alice");
        game.addPlayer("Bob");
    }

    @Test
    void testInitialState() {
        assertEquals(Game.GameState.NOT_STARTED, game.getState());
        assertEquals(2, game.getPlayers().size());
    }

    @Test
    void testStartGame() {
        game.start();
        assertEquals(Game.GameState.IN_PROGRESS, game.getState());
        assertNotNull(game.getCurrentTile());
        assertNotNull(game.getCurrentPlayer());
    }

    @Test
    void testStartGameWithTooFewPlayers() {
        Game newGame = new Game();
        newGame.addPlayer("Solo");

        assertThrows(IllegalStateException.class, () -> newGame.start());
    }

    @Test
    void testAddPlayerAfterStart() {
        game.start();

        assertThrows(IllegalStateException.class, () -> game.addPlayer("Charlie"));
    }

    @Test
    void testGetCurrentPlayer() {
        game.start();
        assertEquals("Alice", game.getCurrentPlayer().getName());
    }

    @Test
    void testEndTurnChangesPlayer() {
        game.start();
        assertEquals("Alice", game.getCurrentPlayer().getName());

        game.endTurn();
        assertEquals("Bob", game.getCurrentPlayer().getName());

        game.endTurn();
        assertEquals("Alice", game.getCurrentPlayer().getName());
    }

    @Test
    void testRotateCurrentTile() {
        game.start();
        Tile tile = game.getCurrentTile();
        TerrainType originalNorth = tile.getSide(Direction.NORTH);

        game.rotateCurrentTile();

        // Après rotation, l'ancien ouest devient nord
        assertNotEquals(originalNorth, tile.getSide(Direction.NORTH));
    }

    @Test
    void testGetValidPositions() {
        game.start();

        var positions = game.getValidPositions();
        // La liste peut être vide selon la tuile, mais ne doit pas être null
        assertNotNull(positions);
    }

    @Test
    void testBoardHasStartingTile() {
        game.start();

        Board board = game.getBoard();
        assertTrue(board.isOccupied(new Position(0, 0)));
    }

    @Test
    void testGetRemainingTilesDecreasesAfterDraw() {
        game.start();
        int initial = game.getRemainingTiles();
        game.endTurn(); // draws another tile
        // Remaining should decrease (or game finishes)
        assertTrue(game.getRemainingTiles() <= initial);
    }

    @Test
    void testPlayersListIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> {
            game.getPlayers().add(new Player("Hacker"));
        });
    }

    @Test
    void testPlaceCurrentTileBeforeStart() {
        // Game pas encore démarrée
        boolean result = game.placeCurrentTile(new Position(1, 0));
        assertFalse(result);
    }

    @Test
    void testDrawTileReturnsNullWhenEmpty() {
        game.start();
        // Vider le deck
        while (game.getRemainingTiles() > 0) {
            game.drawTile();
        }
        assertNull(game.drawTile());
    }
}
