package tests;

import domain.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour la classe Segment.
 */
public class SegmentTest {

    @Test
    void testSegmentCreationWithId() {
        Segment segment = new Segment(TerrainType.CITY, 1);
        assertEquals(TerrainType.CITY, segment.getType());
        assertEquals(1, segment.getId());
        assertFalse(segment.hasMeeple());
        assertNull(segment.getOwner());
    }

    @Test
    void testSegmentCreationWithoutId() {
        Segment segment = new Segment(TerrainType.FIELD);
        assertEquals(TerrainType.FIELD, segment.getType());
        assertEquals(-1, segment.getId());
    }

    @Test
    void testParseSimple() {
        Segment seg = Segment.parse("c");
        assertEquals(TerrainType.CITY, seg.getType());
        assertEquals(-1, seg.getId());
    }

    @Test
    void testParseWithId() {
        Segment seg = Segment.parse("c1");
        assertEquals(TerrainType.CITY, seg.getType());
        assertEquals(1, seg.getId());
    }

    @Test
    void testParseShield() {
        Segment seg = Segment.parse("C");
        assertEquals(TerrainType.CITY_SHIELD, seg.getType());
    }

    @Test
    void testParseRoad() {
        Segment seg = Segment.parse("r");
        assertEquals(TerrainType.ROAD, seg.getType());
    }

    @Test
    void testParseField() {
        Segment seg = Segment.parse("f0");
        assertEquals(TerrainType.FIELD, seg.getType());
        assertEquals(0, seg.getId());
    }

    @Test
    void testParseInvalid() {
        assertThrows(IllegalArgumentException.class, () -> Segment.parse(""));
        assertThrows(IllegalArgumentException.class, () -> Segment.parse(null));
    }

    @Test
    void testSameGroupSameTypeNoId() {
        Segment s1 = new Segment(TerrainType.CITY);
        Segment s2 = new Segment(TerrainType.CITY);
        assertTrue(s1.sameGroup(s2));
    }

    @Test
    void testSameGroupSameTypeAndId() {
        Segment s1 = new Segment(TerrainType.CITY, 0);
        Segment s2 = new Segment(TerrainType.CITY, 0);
        assertTrue(s1.sameGroup(s2));
    }

    @Test
    void testSameGroupDifferentId() {
        Segment s1 = new Segment(TerrainType.CITY, 0);
        Segment s2 = new Segment(TerrainType.CITY, 1);
        assertFalse(s1.sameGroup(s2));
    }

    @Test
    void testSameGroupDifferentType() {
        Segment s1 = new Segment(TerrainType.CITY);
        Segment s2 = new Segment(TerrainType.FIELD);
        assertFalse(s1.sameGroup(s2));
    }

    @Test
    void testSameGroupCityAndShield() {
        Segment s1 = new Segment(TerrainType.CITY);
        Segment s2 = new Segment(TerrainType.CITY_SHIELD);
        assertTrue(s1.sameGroup(s2));
    }

    @Test
    void testSameGroupNull() {
        Segment s1 = new Segment(TerrainType.CITY);
        assertFalse(s1.sameGroup(null));
    }

    @Test
    void testPlaceMeeple() {
        Segment segment = new Segment(TerrainType.CITY);
        Player player = new Player("Alice");

        segment.placeMeeple(player);
        assertTrue(segment.hasMeeple());
        assertEquals(player, segment.getOwner());
    }

    @Test
    void testPlaceMeepleAlreadyOccupied() {
        Segment segment = new Segment(TerrainType.CITY);
        Player player = new Player("Alice");
        segment.placeMeeple(player);

        assertThrows(IllegalStateException.class, () -> segment.placeMeeple(player));
    }

    @Test
    void testRemoveMeeple() {
        Segment segment = new Segment(TerrainType.CITY);
        Player player = new Player("Alice");
        segment.placeMeeple(player);

        segment.removeMeeple();
        assertFalse(segment.hasMeeple());
        assertNull(segment.getOwner());
    }

    @Test
    void testGetNotation() {
        assertEquals("c", new Segment(TerrainType.CITY).getNotation());
        assertEquals("c1", new Segment(TerrainType.CITY, 1).getNotation());
        assertEquals("C", new Segment(TerrainType.CITY_SHIELD).getNotation());
        assertEquals("f", new Segment(TerrainType.FIELD).getNotation());
        assertEquals("r", new Segment(TerrainType.ROAD).getNotation());
    }

    @Test
    void testEqualsAndHashCode() {
        Segment s1 = new Segment(TerrainType.CITY, 1);
        Segment s2 = new Segment(TerrainType.CITY, 1);
        Segment s3 = new Segment(TerrainType.CITY, 2);
        Segment s4 = new Segment(TerrainType.FIELD, 1);

        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotEquals(s1, s3);
        assertNotEquals(s1, s4);
    }

    @Test
    void testToString() {
        Segment seg = new Segment(TerrainType.CITY, 1);
        assertEquals("c1", seg.toString());
    }
}
