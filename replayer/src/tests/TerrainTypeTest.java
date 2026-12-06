package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import domain.TerrainType;

public class TerrainTypeTest {

    @Test
    public void testTerrainTypeSymbols() {
        assertEquals('c', TerrainType.CITY.getSymbol());
        assertEquals('C', TerrainType.CITY_SHIELD.getSymbol());
        assertEquals('f', TerrainType.FIELD.getSymbol());
        assertEquals('r', TerrainType.ROAD.getSymbol());
        assertEquals('s', TerrainType.RIVER.getSymbol());
    }

    @Test
    public void testFromSymbol() {
        assertEquals(TerrainType.CITY, TerrainType.fromSymbol('c'));
        assertEquals(TerrainType.CITY_SHIELD, TerrainType.fromSymbol('C'));
        assertEquals(TerrainType.FIELD, TerrainType.fromSymbol('f'));
        assertEquals(TerrainType.ROAD, TerrainType.fromSymbol('r'));
        assertEquals(TerrainType.RIVER, TerrainType.fromSymbol('s'));
    }

    @Test
    public void testFromSymbolInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            TerrainType.fromSymbol('x');
        });
    }

    @Test
    public void testIsCompatibleWith() {
        // Same types
        assertTrue(TerrainType.CITY.isCompatibleWith(TerrainType.CITY));
        assertTrue(TerrainType.CITY_SHIELD.isCompatibleWith(TerrainType.CITY_SHIELD));
        assertTrue(TerrainType.FIELD.isCompatibleWith(TerrainType.FIELD));
        assertTrue(TerrainType.ROAD.isCompatibleWith(TerrainType.ROAD));
        assertTrue(TerrainType.RIVER.isCompatibleWith(TerrainType.RIVER));

        // Cities compatible with cities
        assertTrue(TerrainType.CITY.isCompatibleWith(TerrainType.CITY_SHIELD));
        assertTrue(TerrainType.CITY_SHIELD.isCompatibleWith(TerrainType.CITY));

        // Other combinations
        assertFalse(TerrainType.CITY.isCompatibleWith(TerrainType.FIELD));
        assertFalse(TerrainType.CITY.isCompatibleWith(TerrainType.ROAD));
        assertFalse(TerrainType.CITY.isCompatibleWith(TerrainType.RIVER));
        assertFalse(TerrainType.FIELD.isCompatibleWith(TerrainType.ROAD));
        assertFalse(TerrainType.FIELD.isCompatibleWith(TerrainType.RIVER));
        assertFalse(TerrainType.ROAD.isCompatibleWith(TerrainType.RIVER));
    }

    @Test
    public void testIsCity() {
        assertTrue(TerrainType.CITY.isCity());
        assertTrue(TerrainType.CITY_SHIELD.isCity());
        assertFalse(TerrainType.FIELD.isCity());
        assertFalse(TerrainType.ROAD.isCity());
        assertFalse(TerrainType.RIVER.isCity());
    }

    @Test
    public void testToString() {
        assertEquals("CITY", TerrainType.CITY.toString());
        assertEquals("CITY_SHIELD", TerrainType.CITY_SHIELD.toString());
        assertEquals("FIELD", TerrainType.FIELD.toString());
        assertEquals("ROAD", TerrainType.ROAD.toString());
        assertEquals("RIVER", TerrainType.RIVER.toString());
    }
}