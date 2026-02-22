package com.bigid.scanner.aggregator;

import com.bigid.scanner.model.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ResultAggregator class.
 */
class ResultAggregatorTest {

    private ResultAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new ResultAggregator();
    }

    @Test
    @DisplayName("Should aggregate results from multiple matchers")
    void testAggregateMultipleResults() {
        Map<String, List<Location>> result1 = new HashMap<>();
        result1.put("James", new ArrayList<>(List.of(new Location(1, 0))));
        
        Map<String, List<Location>> result2 = new HashMap<>();
        result2.put("James", new ArrayList<>(List.of(new Location(1001, 5))));
        result2.put("John", new ArrayList<>(List.of(new Location(1002, 10))));
        
        List<Map<String, List<Location>>> results = List.of(result1, result2);
        
        Map<String, List<Location>> aggregated = aggregator.aggregate(results);
        
        assertEquals(2, aggregated.size());
        assertEquals(2, aggregated.get("James").size());
        assertEquals(1, aggregated.get("John").size());
    }

    @Test
    @DisplayName("Should sort locations by line offset then char offset")
    void testSortLocations() {
        Map<String, List<Location>> result1 = new HashMap<>();
        result1.put("James", new ArrayList<>(List.of(new Location(100, 50))));
        
        Map<String, List<Location>> result2 = new HashMap<>();
        result2.put("James", new ArrayList<>(List.of(new Location(50, 10))));
        
        Map<String, List<Location>> result3 = new HashMap<>();
        result3.put("James", new ArrayList<>(List.of(new Location(50, 5))));
        
        List<Map<String, List<Location>>> results = List.of(result1, result2, result3);
        
        Map<String, List<Location>> aggregated = aggregator.aggregate(results);
        
        List<Location> jamesLocations = aggregated.get("James");
        assertEquals(3, jamesLocations.size());
        assertEquals(new Location(50, 5), jamesLocations.get(0));
        assertEquals(new Location(50, 10), jamesLocations.get(1));
        assertEquals(new Location(100, 50), jamesLocations.get(2));
    }

    @Test
    @DisplayName("Should handle empty results list")
    void testEmptyResultsList() {
        List<Map<String, List<Location>>> results = List.of();
        
        Map<String, List<Location>> aggregated = aggregator.aggregate(results);
        
        assertTrue(aggregated.isEmpty());
    }

    @Test
    @DisplayName("Should handle results with empty maps")
    void testEmptyMaps() {
        Map<String, List<Location>> result1 = new HashMap<>();
        Map<String, List<Location>> result2 = new HashMap<>();
        
        List<Map<String, List<Location>>> results = List.of(result1, result2);
        
        Map<String, List<Location>> aggregated = aggregator.aggregate(results);
        
        assertTrue(aggregated.isEmpty());
    }

    @Test
    @DisplayName("Should print 'No matches found' for empty results")
    void testPrintEmptyResults() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        
        try {
            aggregator.printResults(new HashMap<>());
            assertTrue(outContent.toString().contains("No matches found"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Should print results in correct format")
    void testPrintResultsFormat() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        
        try {
            Map<String, List<Location>> results = new HashMap<>();
            results.put("James", List.of(new Location(1, 0), new Location(2, 5)));
            
            aggregator.printResults(results);
            
            String output = outContent.toString();
            assertTrue(output.contains("James -->"));
            assertTrue(output.contains("[lineOffset=1, charOffset=0]"));
            assertTrue(output.contains("[lineOffset=2, charOffset=5]"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Should print names in alphabetical order")
    void testPrintAlphabeticalOrder() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        
        try {
            Map<String, List<Location>> results = new LinkedHashMap<>();
            results.put("Zack", List.of(new Location(1, 0)));
            results.put("Alice", List.of(new Location(2, 0)));
            results.put("Bob", List.of(new Location(3, 0)));
            
            aggregator.printResults(results);
            
            String output = outContent.toString();
            int aliceIndex = output.indexOf("Alice");
            int bobIndex = output.indexOf("Bob");
            int zackIndex = output.indexOf("Zack");
            
            assertTrue(aliceIndex < bobIndex);
            assertTrue(bobIndex < zackIndex);
        } finally {
            System.setOut(originalOut);
        }
    }
}

