package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour l'enum Direction.
 */
public class DirectionTest {

    @Test
    void testGetIndex() {
        assertEquals(0, Direction.NORTH.getIndex());
        assertEquals(1, Direction.EAST.getIndex());
        assertEquals(2, Direction.SOUTH.getIndex());
        assertEquals(3, Direction.WEST.getIndex());
    }

    @Test
    void testOpposite() {
        assertEquals(Direction.SOUTH, Direction.NORTH.opposite());
        assertEquals(Direction.NORTH, Direction.SOUTH.opposite());
        assertEquals(Direction.WEST, Direction.EAST.opposite());
        assertEquals(Direction.EAST, Direction.WEST.opposite());
    }

    @Test
    void testOppositeIsSymmetric() {
        for (Direction dir : Direction.values()) {
            assertEquals(dir, dir.opposite().opposite());
        }
    }

    @Test
    void testRotateClockwise() {
        assertEquals(Direction.EAST, Direction.NORTH.rotateClockwise());
        assertEquals(Direction.SOUTH, Direction.EAST.rotateClockwise());
        assertEquals(Direction.WEST, Direction.SOUTH.rotateClockwise());
        assertEquals(Direction.NORTH, Direction.WEST.rotateClockwise());
    }

    @Test
    void testFourRotationsReturnToOriginal() {
        for (Direction dir : Direction.values()) {
            Direction rotated = dir;
            for (int i = 0; i < 4; i++) {
                rotated = rotated.rotateClockwise();
            }
            assertEquals(dir, rotated);
        }
    }

    @Test
    void testAllDirectionsPresent() {
        assertEquals(4, Direction.values().length);
    }
}
