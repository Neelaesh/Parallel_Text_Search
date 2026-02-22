package com.bigid.scanner;

import com.bigid.scanner.model.Location;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the TextScanner class.
 */
class TextScannerTest {

    @Test
    @DisplayName("Should find names in simple text")
    void testSimpleText() {
        TextScanner scanner = new TextScanner();
        
        Map<String, List<Location>> results = scanner.scanFromString("Hello James and John!");
        
        assertEquals(2, results.size());
        assertTrue(results.containsKey("James"));
        assertTrue(results.containsKey("John"));
    }

    @Test
    @DisplayName("Should handle empty string")
    void testEmptyString() {
        TextScanner scanner = new TextScanner();
        
        Map<String, List<Location>> results = scanner.scanFromString("");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should handle text with no matches")
    void testNoMatches() {
        TextScanner scanner = new TextScanner();
        
        Map<String, List<Location>> results = scanner.scanFromString("Hello World!");
        
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should find multiple occurrences of same name")
    void testMultipleOccurrences() {
        TextScanner scanner = new TextScanner();
        
        Map<String, List<Location>> results = scanner.scanFromString("James met James");
        
        assertEquals(1, results.size());
        assertEquals(2, results.get("James").size());
    }

    @Test
    @DisplayName("Should work with custom names set")
    void testCustomNames() {
        Set<String> customNames = Set.of("Alice", "Bob");
        TextScanner scanner = new TextScanner(100, 2, customNames);
        
        Map<String, List<Location>> results = scanner.scanFromString("Alice and Bob went out");
        
        assertEquals(2, results.size());
        assertTrue(results.containsKey("Alice"));
        assertTrue(results.containsKey("Bob"));
    }

    @Test
    @DisplayName("Should handle multiline text")
    void testMultilineText() {
        TextScanner scanner = new TextScanner();
        String text = "James is on line 1\nJohn is on line 2\nJames again on line 3";
        
        Map<String, List<Location>> results = scanner.scanFromString(text);
        
        assertEquals(2, results.size());
        assertEquals(2, results.get("James").size());
        assertEquals(1, results.get("John").size());
        
        // Verify line numbers
        assertEquals(1, results.get("James").get(0).lineOffset());
        assertEquals(3, results.get("James").get(1).lineOffset());
        assertEquals(2, results.get("John").get(0).lineOffset());
    }

    @Test
    @DisplayName("Should process text in chunks correctly")
    void testChunkedProcessing() {
        // Use small chunk size to force multiple chunks
        TextScanner scanner = new TextScanner(2, 2, TextScanner.DEFAULT_NAMES);
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append("Line ").append(i).append(" has James\n");
        }
        
        Map<String, List<Location>> results = scanner.scanFromString(sb.toString());
        
        assertEquals(1, results.size());
        assertEquals(10, results.get("James").size());
        
        // Verify all line numbers are correct
        for (int i = 0; i < 10; i++) {
            assertEquals(i + 1, results.get("James").get(i).lineOffset());
        }
    }

    @Test
    @DisplayName("Should find all 50 default names")
    void testAllDefaultNames() {
        TextScanner scanner = new TextScanner();
        
        // Create text with all default names
        String text = String.join(" ", TextScanner.DEFAULT_NAMES);
        
        Map<String, List<Location>> results = scanner.scanFromString(text);
        
        assertEquals(50, results.size());
        for (String name : TextScanner.DEFAULT_NAMES) {
            assertTrue(results.containsKey(name), "Should find name: " + name);
        }
    }

    @Test
    @DisplayName("Should handle concurrent processing correctly")
    void testConcurrentProcessing() {
        // Use multiple threads with many chunks
        TextScanner scanner = new TextScanner(10, 4, Set.of("Test"));
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append("Line ").append(i).append(" Test value\n");
        }
        
        Map<String, List<Location>> results = scanner.scanFromString(sb.toString());
        
        assertEquals(1, results.size());
        assertEquals(100, results.get("Test").size());
    }

    @Test
    @DisplayName("Should handle single line input")
    void testSingleLine() {
        TextScanner scanner = new TextScanner();
        
        Map<String, List<Location>> results = scanner.scanFromString("Michael is here");
        
        assertEquals(1, results.size());
        assertEquals(new Location(1, 0), results.get("Michael").get(0));
    }

    @Test
    @DisplayName("Should find names as substrings")
    void testSubstringMatches() {
        TextScanner scanner = new TextScanner();
        
        // "Mark" appears in "Marksman"
        Map<String, List<Location>> results = scanner.scanFromString("The Marksman met Mark");
        
        assertEquals(1, results.size());
        assertEquals(2, results.get("Mark").size());
    }
}

