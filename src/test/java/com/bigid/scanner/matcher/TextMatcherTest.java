package com.bigid.scanner.matcher;

import com.bigid.scanner.model.Location;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the TextMatcher class.
 */
class TextMatcherTest {

    @Test
    @DisplayName("Should find single name in text")
    void testSingleMatch() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher("Hello James!", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(1, results.size());
        assertTrue(results.containsKey("James"));
        assertEquals(1, results.get("James").size());
        assertEquals(new Location(1, 6), results.get("James").get(0));
    }

    @Test
    @DisplayName("Should find multiple names in text")
    void testMultipleNames() {
        Set<String> names = Set.of("James", "John");
        TextMatcher matcher = new TextMatcher("James met John today", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(2, results.size());
        assertTrue(results.containsKey("James"));
        assertTrue(results.containsKey("John"));
    }

    @Test
    @DisplayName("Should find same name multiple times on same line")
    void testMultipleOccurrencesSameLine() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher("James met James again", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(1, results.size());
        assertEquals(2, results.get("James").size());
        assertEquals(new Location(1, 0), results.get("James").get(0));
        assertEquals(new Location(1, 10), results.get("James").get(1));
    }

    @Test
    @DisplayName("Should handle multiple lines correctly")
    void testMultipleLines() {
        Set<String> names = Set.of("James", "John");
        String text = "James is here\nJohn is there\nJames again";
        TextMatcher matcher = new TextMatcher(text, 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(2, results.size());
        assertEquals(2, results.get("James").size());
        assertEquals(1, results.get("John").size());
        
        // James on line 1 and line 3
        assertEquals(new Location(1, 0), results.get("James").get(0));
        assertEquals(new Location(3, 0), results.get("James").get(1));
        
        // John on line 2
        assertEquals(new Location(2, 0), results.get("John").get(0));
    }

    @Test
    @DisplayName("Should use correct line offset")
    void testLineOffset() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher("Hello James!", 1000, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(new Location(1000, 6), results.get("James").get(0));
    }

    @Test
    @DisplayName("Should return empty map for empty text")
    void testEmptyText() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher("", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should return empty map for null text")
    void testNullText() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher(null, 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should return empty map when no matches found")
    void testNoMatches() {
        Set<String> names = Set.of("James", "John");
        TextMatcher matcher = new TextMatcher("Hello World!", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find name at start of line")
    void testNameAtStart() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher("James is here", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(new Location(1, 0), results.get("James").get(0));
    }

    @Test
    @DisplayName("Should find name at end of line")
    void testNameAtEnd() {
        Set<String> names = Set.of("James");
        TextMatcher matcher = new TextMatcher("Hello James", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(new Location(1, 6), results.get("James").get(0));
    }

    @Test
    @DisplayName("Should find name as substring")
    void testSubstringMatch() {
        Set<String> names = Set.of("Mark");
        TextMatcher matcher = new TextMatcher("The Marksman is here", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertEquals(1, results.size());
        assertEquals(new Location(1, 4), results.get("Mark").get(0));
    }

    @Test
    @DisplayName("Should handle empty names set")
    void testEmptyNamesSet() {
        Set<String> names = Set.of();
        TextMatcher matcher = new TextMatcher("Hello James!", 1, names);
        
        Map<String, List<Location>> results = matcher.call();
        
        assertTrue(results.isEmpty());
    }
}

