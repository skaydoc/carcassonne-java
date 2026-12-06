package tests;

import domain.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour le parser de tuiles.
 */
public class TileParserTest {

    @Test
    void testParseSimpleTile() {
        Tile tile = TileParser.parse("c-f-c-f");
        assertEquals(TerrainType.CITY, tile.getSide(Direction.NORTH));
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.EAST));
        assertEquals(TerrainType.CITY, tile.getSide(Direction.SOUTH));
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.WEST));
    }

    @Test
    void testParseTileWithRoad() {
        Tile tile = TileParser.parse("f-frf-f-frf");
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.NORTH));
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.EAST));
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.SOUTH));
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.WEST));
    }

    @Test
    void testParseTileWithAbbey() {
        Tile tile = TileParser.parse("f-f-f-f:A");
        assertTrue(tile.hasAbbey());
        assertEquals(TerrainType.FIELD, tile.getSide(Direction.NORTH));
    }

    @Test
    void testParseTileWithShield() {
        Tile tile = TileParser.parse("C-C-f-f");
        assertEquals(TerrainType.CITY_SHIELD, tile.getSide(Direction.NORTH));
        assertEquals(TerrainType.CITY_SHIELD, tile.getSide(Direction.EAST));
    }

    @Test
    void testParseStartingTile() {
        Tile tile = TileDefinitions.getStartingTile();
        assertNotNull(tile);
        assertEquals(TerrainType.CITY, tile.getSide(Direction.NORTH));
        assertEquals(TerrainType.ROAD, tile.getSide(Direction.EAST));
    }

    @Test
    void testTileRotation() {
        Tile tile = TileParser.parse("c-f-f-f");
        assertEquals(TerrainType.CITY, tile.getSide(Direction.NORTH));

        tile.rotate();
        assertEquals(TerrainType.CITY, tile.getSide(Direction.EAST));

        tile.rotate();
        assertEquals(TerrainType.CITY, tile.getSide(Direction.SOUTH));
    }
}
