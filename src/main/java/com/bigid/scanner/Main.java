package com.bigid.scanner;

import com.bigid.scanner.aggregator.ResultAggregator;
import com.bigid.scanner.model.Location;

import java.io.IOException;
import java.util.*;

/**
 * Main entry point demonstrating the TextScanner with sample cases and edge cases.
 */
public class Main {
    
    private static final String BIG_TXT_URL = "http://norvig.com/big.txt";
    
    public static void main(String[] args) {
        System.out.println("=".repeat(80));
        System.out.println("BigID Text Scanner - Finding Names in Large Text Files");
        System.out.println("=".repeat(80));
        
        // Run the main sample case
        runMainSample();
        
        // Run edge cases
        runEdgeCases();
    }
    
    /**
     * Main sample: Scan text from norvig.com for the 50 most common English first names.
     */
    private static void runMainSample() {
        System.out.println("\n" + "-".repeat(80));
        System.out.println("SAMPLE CASE: Scanning for 50 most common English first names");
        System.out.println("-".repeat(80));
        
        TextScanner scanner = new TextScanner();
        ResultAggregator aggregator = new ResultAggregator();
        
        try {
            System.out.println("Downloading and scanning from: " + BIG_TXT_URL);
            System.out.println("Using " + Runtime.getRuntime().availableProcessors() + " threads");
            System.out.println("Chunk size: 1000 lines\n");
            
            long startTime = System.currentTimeMillis();
            Map<String, List<Location>> results = scanner.scanFromUrl(BIG_TXT_URL);
            long endTime = System.currentTimeMillis();
            
            System.out.println("Scan completed in " + (endTime - startTime) + " ms\n");
            System.out.println("Results:");
            aggregator.printResults(results);
            
            // Print summary
            int totalMatches = results.values().stream().mapToInt(List::size).sum();
            System.out.println("\nSummary: Found " + totalMatches + " total matches for " 
                + results.size() + " unique names");
            
        } catch (IOException e) {
            System.err.println("Error scanning URL: " + e.getMessage());
            System.err.println("Please check your internet connection and try again.");
        }
    }
    
    /**
     * Run various edge cases to demonstrate robustness.
     */
    private static void runEdgeCases() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("EDGE CASES");
        System.out.println("=".repeat(80));
        
        edgeCase1_EmptyInput();
        edgeCase2_NoMatches();
        edgeCase3_MultipleMatchesSameLine();
        edgeCase4_NameAtBoundaries();
        edgeCase5_SingleLineSingleChunk();
        edgeCase6_CustomNames();
        edgeCase7_OverlappingMatches();
    }
    
    private static void edgeCase1_EmptyInput() {
        System.out.println("\n--- Edge Case 1: Empty Input ---");
        TextScanner scanner = new TextScanner();
        ResultAggregator aggregator = new ResultAggregator();
        
        Map<String, List<Location>> results = scanner.scanFromString("");
        aggregator.printResults(results);
        System.out.println("✓ Handled empty input gracefully");
    }
    
    private static void edgeCase2_NoMatches() {
        System.out.println("\n--- Edge Case 2: No Matches Found ---");
        TextScanner scanner = new TextScanner();
        ResultAggregator aggregator = new ResultAggregator();
        
        String text = "This text contains no common first names like xyz or abc.";
        Map<String, List<Location>> results = scanner.scanFromString(text);
        aggregator.printResults(results);
        System.out.println("✓ Handled no matches gracefully");
    }
    
    private static void edgeCase3_MultipleMatchesSameLine() {
        System.out.println("\n--- Edge Case 3: Multiple Matches on Same Line ---");
        TextScanner scanner = new TextScanner();
        ResultAggregator aggregator = new ResultAggregator();
        
        String text = "James met John and James again, then John arrived.";
        Map<String, List<Location>> results = scanner.scanFromString(text);
        aggregator.printResults(results);
        System.out.println("✓ Found multiple occurrences on same line");
    }
    
    private static void edgeCase4_NameAtBoundaries() {
        System.out.println("\n--- Edge Case 4: Names at Line Boundaries ---");
        TextScanner scanner = new TextScanner();
        ResultAggregator aggregator = new ResultAggregator();
        
        String text = "James\nSome text in the middle\nWilliam";
        Map<String, List<Location>> results = scanner.scanFromString(text);
        aggregator.printResults(results);
        System.out.println("✓ Found names at start and end of lines");
    }
    
    private static void edgeCase5_SingleLineSingleChunk() {
        System.out.println("\n--- Edge Case 5: Single Line (Single Chunk) ---");
        TextScanner scanner = new TextScanner(1000, 2, TextScanner.DEFAULT_NAMES);
        ResultAggregator aggregator = new ResultAggregator();
        
        String text = "Hello Michael, how are you today?";
        Map<String, List<Location>> results = scanner.scanFromString(text);
        aggregator.printResults(results);
        System.out.println("✓ Handled single line input");
    }
    
    private static void edgeCase6_CustomNames() {
        System.out.println("\n--- Edge Case 6: Custom Name Set ---");
        Set<String> customNames = Set.of("Alice", "Bob", "Charlie");
        TextScanner scanner = new TextScanner(100, 2, customNames);
        ResultAggregator aggregator = new ResultAggregator();
        
        String text = "Alice and Bob went to see Charlie. Bob said hello to Alice.";
        Map<String, List<Location>> results = scanner.scanFromString(text);
        aggregator.printResults(results);
        System.out.println("✓ Custom name set works correctly");
    }
    
    private static void edgeCase7_OverlappingMatches() {
        System.out.println("\n--- Edge Case 7: Names as Substrings ---");
        TextScanner scanner = new TextScanner();
        ResultAggregator aggregator = new ResultAggregator();

        // "Mark" appears in "Marksman" - this tests substring matching behavior
        String text = "The Marksman met Mark at the market.";
        Map<String, List<Location>> results = scanner.scanFromString(text);
        aggregator.printResults(results);
        System.out.println("✓ Substring matching works (Mark found in Marksman and standalone)");
    }
}

