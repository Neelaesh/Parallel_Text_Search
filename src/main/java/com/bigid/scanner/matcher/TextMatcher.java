package com.bigid.scanner.matcher;

import com.bigid.scanner.model.Location;

import java.util.*;
import java.util.concurrent.Callable;

/**
 * Matcher module that searches for specific strings in a text chunk.
 * Runs as a separate thread (Callable) and returns a map of found names to their locations.
 */
public class TextMatcher implements Callable<Map<String, List<Location>>> {
    
    private final String textChunk;
    private final int startingLineOffset;
    private final Set<String> namesToFind;
    
    /**
     * Creates a new TextMatcher.
     * 
     * @param textChunk The text chunk to search in
     * @param startingLineOffset The line number offset for the first line of this chunk (1-based)
     * @param namesToFind The set of names/strings to search for
     */
    public TextMatcher(String textChunk, int startingLineOffset, Set<String> namesToFind) {
        this.textChunk = textChunk;
        this.startingLineOffset = startingLineOffset;
        this.namesToFind = namesToFind;
    }
    
    @Override
    public Map<String, List<Location>> call() {
        Map<String, List<Location>> results = new HashMap<>();
        
        if (textChunk == null || textChunk.isEmpty()) {
            return results;
        }
        
        String[] lines = textChunk.split("\n", -1);
        
        for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
            String line = lines[lineIndex];
            int absoluteLineNumber = startingLineOffset + lineIndex;
            
            for (String name : namesToFind) {
                findAllOccurrences(line, name, absoluteLineNumber, results);
            }
        }
        
        return results;
    }
    
    /**
     * Finds all occurrences of a name in a line and adds them to the results map.
     * 
     * @param line The line to search in
     * @param name The name to search for
     * @param lineNumber The absolute line number
     * @param results The results map to add findings to
     */
    private void findAllOccurrences(String line, String name, int lineNumber, 
                                     Map<String, List<Location>> results) {
        int index = 0;
        while ((index = line.indexOf(name, index)) != -1) {
            Location location = new Location(lineNumber, index);
            results.computeIfAbsent(name, k -> new ArrayList<>()).add(location);
            index += 1; // Move forward to find overlapping matches
        }
    }
}

