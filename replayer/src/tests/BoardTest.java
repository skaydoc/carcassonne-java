package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Tests pour la classe Board.
 */
public class BoardTest {

    private Board board;
    private Tile startTile;

    @BeforeEach
    void setUp() {
        board = new Board();
        startTile = new Tile("START", TerrainType.CITY, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD);
        board.placeStartingTile(startTile);
    }

    @Test
    void testPlaceStartingTile() {
        assertEquals(1, board.getTileCount());
        assertNotNull(board.getTileAt(new Position(0, 0)));
    }

    @Test
    void testIsOccupied() {
        assertTrue(board.isOccupied(new Position(0, 0)));
        assertFalse(board.isOccupied(new Position(1, 0)));
    }

    @Test
    void testPlaceTileValidPosition() {
        // (0,-1) est au SUD de (0,0). newTile.NORTH=FIELD doit matcher
        // startTile.SOUTH=FIELD
        Tile newTile = new Tile("T1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        boolean result = board.placeTile(newTile, new Position(0, -1));
        assertTrue(result);
        assertEquals(2, board.getTileCount());
    }

    @Test
    void testPlaceTileOccupiedPosition() {
        Tile newTile = new Tile("T1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        boolean result = board.placeTile(newTile, new Position(0, 0));
        assertFalse(result);
    }

    @Test
    void testPlaceTileNoNeighbor() {
        Tile newTile = new Tile("T1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        boolean result = board.placeTile(newTile, new Position(5, 5));
        assertFalse(result);
    }

    @Test
    void testPlaceTileIncompatible() {
        // (0,-1) est au SUD de (0,0). newTile.NORTH=CITY ne matche pas
        // startTile.SOUTH=FIELD
        Tile newTile = new Tile("T1", TerrainType.CITY, TerrainType.FIELD, TerrainType.ROAD, TerrainType.FIELD);
        boolean result = board.placeTile(newTile, new Position(0, -1));
        assertFalse(result);
    }

    @Test
    void testGetValidPositions() {
        // fieldTile all-FIELD: seul (0,-1) est valide car startTile.SOUTH=FIELD
        Tile fieldTile = new Tile("F1", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        List<Position> validPositions = board.getValidPositions(fieldTile);
        assertTrue(validPositions.contains(new Position(0, -1)));
    }

    @Test
    void testGetValidPositionsForRoadTile() {
        Tile roadTile = new Tile("R1", TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD, TerrainType.FIELD);
        List<Position> validPositions = board.getValidPositions(roadTile);
        assertNotNull(validPositions);
    }

    @Test
    void testForcePlaceTile() {
        // Force place sans respecter les règles de compatibilité
        Tile incompatible = new Tile("X1", TerrainType.CITY, TerrainType.CITY, TerrainType.CITY, TerrainType.CITY);
        board.forcePlaceTile(incompatible, new Position(0, -1));
        assertEquals(2, board.getTileCount());
        assertEquals(incompatible, board.getTileAt(new Position(0, -1)));
    }

    @Test
    void testRemoveTile() {
        Tile newTile = new Tile("T2", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        board.forcePlaceTile(newTile, new Position(0, -1));
        assertEquals(2, board.getTileCount());

        Tile removed = board.removeTile(new Position(0, -1));
        assertEquals(newTile, removed);
        assertEquals(1, board.getTileCount());
    }

    @Test
    void testRemoveTileEmptyPosition() {
        Tile removed = board.removeTile(new Position(5, 5));
        assertNull(removed);
    }

    @Test
    void testGetOccupiedPositions() {
        assertTrue(board.getOccupiedPositions().contains(new Position(0, 0)));
        assertEquals(1, board.getOccupiedPositions().size());
    }

    @Test
    void testGetLastPlacedPosition() {
        assertEquals(new Position(0, 0), board.getLastPlacedPosition());

        Tile newTile = new Tile("T3", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        board.forcePlaceTile(newTile, new Position(0, -1));
        assertEquals(new Position(0, -1), board.getLastPlacedPosition());
    }

    @Test
    void testCanPlaceTile() {
        Tile fieldTile = new Tile("F2", TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD);
        // (0,-1) : startTile.SOUTH=FIELD matches fieldTile.NORTH=FIELD
        assertTrue(board.canPlaceTile(fieldTile, new Position(0, -1)));
        // (0,0) est occupé
        assertFalse(board.canPlaceTile(fieldTile, new Position(0, 0)));
        // (5,5) pas de voisin
        assertFalse(board.canPlaceTile(fieldTile, new Position(5, 5)));
    }
}
