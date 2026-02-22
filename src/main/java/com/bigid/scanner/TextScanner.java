package com.bigid.scanner;

import com.bigid.scanner.aggregator.ResultAggregator;
import com.bigid.scanner.matcher.TextMatcher;
import com.bigid.scanner.model.Location;

import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.concurrent.*;

/**
 * Main module that orchestrates the text scanning process.
 * Reads a large text file in chunks and coordinates concurrent matchers.
 */
public class TextScanner {
    
    private static final int DEFAULT_CHUNK_LINE_SIZE = 1000; // lines per chunk
    private static final int DEFAULT_THREAD_POOL_SIZE = Runtime.getRuntime().availableProcessors();
    
    private final int chunkLineSize;
    private final int threadPoolSize;
    private final Set<String> namesToFind;
    
    /**
     * The 50 most common English first names to search for.
     */
    public static final Set<String> DEFAULT_NAMES = Set.of(
        "James", "John", "Robert", "Michael", "William", "David", "Richard", "Charles",
        "Joseph", "Thomas", "Christopher", "Daniel", "Paul", "Mark", "Donald", "George",
        "Kenneth", "Steven", "Edward", "Brian", "Ronald", "Anthony", "Kevin", "Jason",
        "Matthew", "Gary", "Timothy", "Jose", "Larry", "Jeffrey", "Frank", "Scott",
        "Eric", "Stephen", "Andrew", "Raymond", "Gregory", "Joshua", "Jerry", "Dennis",
        "Walter", "Patrick", "Peter", "Harold", "Douglas", "Henry", "Carl", "Arthur",
        "Ryan", "Roger"
    );
    
    public TextScanner() {
        this(DEFAULT_CHUNK_LINE_SIZE, DEFAULT_THREAD_POOL_SIZE, DEFAULT_NAMES);
    }
    
    public TextScanner(int chunkLineSize, int threadPoolSize, Set<String> namesToFind) {
        this.chunkLineSize = chunkLineSize;
        this.threadPoolSize = threadPoolSize;
        this.namesToFind = namesToFind;
    }
    
    /**
     * Scans text from a URL for the configured names.
     * 
     * @param urlString The URL to fetch text from
     * @return Aggregated results map
     * @throws IOException If there's an error reading from the URL
     */
    public Map<String, List<Location>> scanFromUrl(String urlString) throws IOException {
        try {
            URI uri = URI.create(urlString);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(uri.toURL().openStream()))) {
                return scanFromReader(reader);
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid URL: " + urlString, e);
        }
    }
    
    /**
     * Scans text from a string for the configured names.
     * 
     * @param text The text to scan
     * @return Aggregated results map
     */
    public Map<String, List<Location>> scanFromString(String text) {
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            return scanFromReader(reader);
        } catch (IOException e) {
            throw new RuntimeException("Unexpected error reading from string", e);
        }
    }
    
    /**
     * Core scanning logic that reads from a BufferedReader.
     */
    private Map<String, List<Location>> scanFromReader(BufferedReader reader) throws IOException {
        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<Future<Map<String, List<Location>>>> futures = new ArrayList<>();
        
        // Read the text in chunks and submit to matchers
        try {
            int currentLineOffset = 1; // 1-based line numbering
            StringBuilder chunkBuilder = new StringBuilder();
            int linesInChunk = 0;
            String line;
            
            while ((line = reader.readLine()) != null) {
                if (linesInChunk > 0) {
                    chunkBuilder.append("\n");
                }
                chunkBuilder.append(line);
                linesInChunk++;
                
                if (linesInChunk >= chunkLineSize) {
                    // Submit chunk for processing
                    String chunk = chunkBuilder.toString();
                    int startOffset = currentLineOffset;
                    // Text Matcher will calculate and return the locations of names in the chunk (Map<String, List<Location>>)
                    futures.add(executor.submit(new TextMatcher(chunk, startOffset, namesToFind)));
                    
                    // Reset for next chunk
                    currentLineOffset += linesInChunk;
                    chunkBuilder = new StringBuilder();
                    linesInChunk = 0;
                }
            }
            
            // Process remaining lines
            if (linesInChunk > 0) {
                String chunk = chunkBuilder.toString();
                futures.add(executor.submit(new TextMatcher(chunk, currentLineOffset, namesToFind)));
            }
            
            // Collect results
            List<Map<String, List<Location>>> results = new ArrayList<>();
            for (Future<Map<String, List<Location>>> future : futures) {
                try {
                    results.add(future.get());
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Error processing chunk: " + e.getMessage());
                }
            }
            
            // Aggregate results
            ResultAggregator aggregator = new ResultAggregator();
            return aggregator.aggregate(results);
            
        } finally {
            executor.shutdown();
        }
    }
}

