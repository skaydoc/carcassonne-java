package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la classe Position.
 */
public class PositionTest {

    @Test
    void testCreation() {
        Position pos = new Position(3, -5);
        assertEquals(3, pos.getX());
        assertEquals(-5, pos.getY());
    }

    @Test
    void testNeighborNorth() {
        Position pos = new Position(0, 0);
        Position north = pos.neighbor(Direction.NORTH);
        assertEquals(0, north.getX());
        assertEquals(1, north.getY());
    }

    @Test
    void testNeighborSouth() {
        Position pos = new Position(0, 0);
        Position south = pos.neighbor(Direction.SOUTH);
        assertEquals(0, south.getX());
        assertEquals(-1, south.getY());
    }

    @Test
    void testNeighborEast() {
        Position pos = new Position(0, 0);
        Position east = pos.neighbor(Direction.EAST);
        assertEquals(1, east.getX());
        assertEquals(0, east.getY());
    }

    @Test
    void testNeighborWest() {
        Position pos = new Position(0, 0);
        Position west = pos.neighbor(Direction.WEST);
        assertEquals(-1, west.getX());
        assertEquals(0, west.getY());
    }

    @Test
    void testNeighborOppositeReturnsOriginal() {
        Position pos = new Position(2, 3);
        for (Direction dir : Direction.values()) {
            Position neighbor = pos.neighbor(dir);
            Position backToOriginal = neighbor.neighbor(dir.opposite());
            assertEquals(pos, backToOriginal);
        }
    }

    @Test
    void testEqualsSameCoords() {
        Position p1 = new Position(1, 2);
        Position p2 = new Position(1, 2);
        assertEquals(p1, p2);
    }

    @Test
    void testEqualsDifferentCoords() {
        Position p1 = new Position(1, 2);
        Position p2 = new Position(2, 1);
        assertNotEquals(p1, p2);
    }

    @Test
    void testEqualsSameObject() {
        Position p1 = new Position(1, 2);
        assertEquals(p1, p1);
    }

    @Test
    void testEqualsNull() {
        Position p1 = new Position(1, 2);
        assertNotEquals(null, p1);
    }

    @Test
    void testEqualsOtherType() {
        Position p1 = new Position(1, 2);
        assertNotEquals("not a position", p1);
    }

    @Test
    void testHashCodeConsistency() {
        Position p1 = new Position(1, 2);
        Position p2 = new Position(1, 2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void testHashCodeDifferentPositions() {
        Position p1 = new Position(1, 2);
        Position p2 = new Position(3, 4);
        assertNotEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void testToString() {
        Position pos = new Position(5, -3);
        assertEquals("(5, -3)", pos.toString());
    }
}
