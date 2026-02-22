package com.bigid.scanner.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Location record.
 */
class LocationTest {

    @Test
    @DisplayName("Location should store lineOffset and charOffset correctly")
    void testLocationCreation() {
        Location location = new Location(100, 50);
        
        assertEquals(100, location.lineOffset());
        assertEquals(50, location.charOffset());
    }

    @Test
    @DisplayName("Location toString should match expected format")
    void testToString() {
        Location location = new Location(13000, 19775);
        
        String expected = "[lineOffset=13000, charOffset=19775]";
        assertEquals(expected, location.toString());
    }

    @Test
    @DisplayName("Location should handle zero values")
    void testZeroValues() {
        Location location = new Location(0, 0);
        
        assertEquals(0, location.lineOffset());
        assertEquals(0, location.charOffset());
        assertEquals("[lineOffset=0, charOffset=0]", location.toString());
    }

    @Test
    @DisplayName("Location should handle large values")
    void testLargeValues() {
        Location location = new Location(Integer.MAX_VALUE, Integer.MAX_VALUE);
        
        assertEquals(Integer.MAX_VALUE, location.lineOffset());
        assertEquals(Integer.MAX_VALUE, location.charOffset());
    }

    @Test
    @DisplayName("Two locations with same values should be equal")
    void testEquality() {
        Location loc1 = new Location(100, 50);
        Location loc2 = new Location(100, 50);
        
        assertEquals(loc1, loc2);
        assertEquals(loc1.hashCode(), loc2.hashCode());
    }

    @Test
    @DisplayName("Two locations with different values should not be equal")
    void testInequality() {
        Location loc1 = new Location(100, 50);
        Location loc2 = new Location(100, 51);
        Location loc3 = new Location(101, 50);
        
        assertNotEquals(loc1, loc2);
        assertNotEquals(loc1, loc3);
    }
}

