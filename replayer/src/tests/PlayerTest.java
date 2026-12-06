package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la classe Player.
 */
public class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("Alice");
    }

    @Test
    void testInitialState() {
        assertEquals("Alice", player.getName());
        assertEquals(0, player.getScore());
        assertEquals(7, player.getAvailableMeepleCount());
    }

    @Test
    void testAddScore() {
        player.addScore(5);
        assertEquals(5, player.getScore());

        player.addScore(3);
        assertEquals(8, player.getScore());
    }

    @Test
    void testHasMeepleAvailable() {
        assertTrue(player.hasMeepleAvailable());
    }

    @Test
    void testGetAvailableMeeple() {
        Meeple meeple = player.getAvailableMeeple();
        assertNotNull(meeple);
        assertEquals(player, meeple.getOwner());
    }

    @Test
    void testMeepleCountAfterPlacement() {
        Meeple meeple = player.getAvailableMeeple();
        Tile tile = new Tile("T1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);

        meeple.place(tile, new Position(0, 0), Direction.NORTH);

        assertEquals(6, player.getAvailableMeepleCount());
    }

    @Test
    void testMeepleCountAfterRetrieval() {
        Meeple meeple = player.getAvailableMeeple();
        Tile tile = new Tile("T1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);

        meeple.place(tile, new Position(0, 0), Direction.NORTH);
        assertEquals(6, player.getAvailableMeepleCount());

        meeple.retrieve();
        assertEquals(7, player.getAvailableMeepleCount());
    }

    @Test
    void testInitialMeeplesConstant() {
        assertEquals(7, Player.INITIAL_MEEPLES);
    }

    @Test
    void testGetMeeplesListSize() {
        assertEquals(7, player.getMeeples().size());
    }

    @Test
    void testToString() {
        String result = player.toString();
        assertTrue(result.contains("Alice"));
        assertTrue(result.contains("score=0"));
    }

    @Test
    void testNoMeepleAvailableWhenAllPlaced() {
        Tile tile = new Tile("T2", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        // Place tous les 7 meeples
        for (int i = 0; i < Player.INITIAL_MEEPLES; i++) {
            Meeple m = player.getAvailableMeeple();
            assertNotNull(m);
            m.place(tile, new Position(i, 0), Direction.NORTH);
        }
        assertEquals(0, player.getAvailableMeepleCount());
        assertFalse(player.hasMeepleAvailable());
        assertNull(player.getAvailableMeeple());
    }
}
