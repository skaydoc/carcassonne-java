package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la classe Tile.
 */
public class TileTest {

    private Tile tile;

    @BeforeEach
    void setUp() {
        // Tuile avec : Nord=CITY, Est=ROAD, Sud=FIELD, Ouest=ROAD
        tile = new Tile("TEST", TerrainType.CITY, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD);
    }

    @Test
    void testGetSide() {
        assertEquals(TerrainType.CITY, tile.getSide(Direction.NORTH));
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.EAST));
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.SOUTH));
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.WEST));
    }

    @Test
    void testRotateOnce() {
        tile.rotate();
        // Après rotation 90° horaire : Ouest->Nord, Nord->Est, Est->Sud, Sud->Ouest
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.NORTH)); // ancien Ouest
        assertEquals(TerrainType.CITY, tile.getSide(Direction.EAST)); // ancien Nord
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.SOUTH)); // ancien Est
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.WEST)); // ancien Sud
    }

    @Test
    void testRotateFourTimes() {
        // 4 rotations = retour à l'état initial
        TerrainType originalNorth = tile.getSide(Direction.NORTH);
        TerrainType originalEast = tile.getSide(Direction.EAST);

        tile.rotate();
        tile.rotate();
        tile.rotate();
        tile.rotate();

        assertEquals(originalNorth, tile.getSide(Direction.NORTH));
        assertEquals(originalEast, tile.getSide(Direction.EAST));
    }

    @Test
    void testCanConnectMatchingSides() {
        Tile tile1 = new Tile("T1", TerrainType.FIELD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.FIELD);
        Tile tile2 = new Tile("T2", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.ROAD);

        assertTrue(tile1.canConnect(tile2, Direction.EAST));
    }

    @Test
    void testCanConnectMismatchingSides() {
        Tile tile1 = new Tile("T1", TerrainType.FIELD, TerrainType.CITY, TerrainType.FIELD, TerrainType.FIELD);
        Tile tile2 = new Tile("T2", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.ROAD);

        assertFalse(tile1.canConnect(tile2, Direction.EAST));
    }

    @Test
    void testCanConnectWithNull() {
        assertTrue(tile.canConnect(null, Direction.NORTH));
    }

    @Test
    void testHasAbbey() {
        Tile normalTile = new Tile("N1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        Tile abbeyTile = new Tile("A1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD,
                true);

        assertFalse(normalTile.hasAbbey());
        assertTrue(abbeyTile.hasAbbey());
    }
}
