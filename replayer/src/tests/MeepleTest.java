package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la classe Meeple.
 */
public class MeepleTest {

    private Player player;
    private Meeple meeple;
    private Tile tile;

    @BeforeEach
    void setUp() {
        player = new Player("TestPlayer");
        meeple = player.getAvailableMeeple();
        tile = new Tile("T1", TerrainType.CITY, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD);
    }

    @Test
    void testMeepleCreation() {
        assertNotNull(meeple);
        assertEquals(player, meeple.getOwner());
        assertFalse(meeple.isPlaced());
        assertNull(meeple.getPosition());
        assertNull(meeple.getTile());
        assertNull(meeple.getPlacedOn());
        assertNull(meeple.getFeatureType());
    }

    @Test
    void testPlaceMeeple() {
        Position pos = new Position(0, 0);
        meeple.place(tile, pos, Direction.NORTH);

        assertTrue(meeple.isPlaced());
        assertEquals(tile, meeple.getTile());
        assertEquals(pos, meeple.getPosition());
        assertEquals(Direction.NORTH, meeple.getPlacedOn());
        assertEquals(TerrainType.CITY, meeple.getFeatureType());
    }

    @Test
    void testPlaceMeepleWithFeatureType() {
        Position pos = new Position(1, 1);
        meeple.place(tile, pos, Direction.EAST, TerrainType.ROAD);

        assertTrue(meeple.isPlaced());
        assertEquals(TerrainType.ROAD, meeple.getFeatureType());
    }

    @Test
    void testRetrieveMeeple() {
        Position pos = new Position(0, 0);
        meeple.place(tile, pos, Direction.NORTH);
        assertTrue(meeple.isPlaced());

        meeple.retrieve();
        assertFalse(meeple.isPlaced());
        assertNull(meeple.getPosition());
        assertNull(meeple.getTile());
        assertNull(meeple.getPlacedOn());
        assertNull(meeple.getFeatureType());
    }

    @Test
    void testPlaceAndRetrieveMultipleTimes() {
        Position pos1 = new Position(0, 0);
        meeple.place(tile, pos1, Direction.NORTH);
        assertTrue(meeple.isPlaced());

        meeple.retrieve();
        assertFalse(meeple.isPlaced());

        Position pos2 = new Position(1, 0);
        meeple.place(tile, pos2, Direction.SOUTH);
        assertTrue(meeple.isPlaced());
        assertEquals(pos2, meeple.getPosition());
    }

    @Test
    void testToStringAvailable() {
        String result = meeple.toString();
        assertTrue(result.contains("available"));
        assertTrue(result.contains("TestPlayer"));
    }

    @Test
    void testToStringPlaced() {
        meeple.place(tile, new Position(2, 3), Direction.EAST);
        String result = meeple.toString();
        assertTrue(result.contains("TestPlayer"));
        assertTrue(result.contains("(2, 3)"));
    }
}
