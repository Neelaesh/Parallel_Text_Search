package com.bigid.scanner.aggregator;

import com.bigid.scanner.model.Location;

import java.util.*;

/**
 * Aggregator module that combines results from all matchers and prints them.
 */
public class ResultAggregator {
    
    /**
     * Aggregates results from multiple matchers into a single map.
     * 
     * @param matcherResults List of results from individual matchers
     * @return Combined map of names to all their locations across all chunks
     */
    public Map<String, List<Location>> aggregate(List<Map<String, List<Location>>> matcherResults) {
        Map<String, List<Location>> aggregatedResults = new HashMap<>();
        
        for (Map<String, List<Location>> result : matcherResults) {
            for (Map.Entry<String, List<Location>> entry : result.entrySet()) {
                aggregatedResults
                    .computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                    .addAll(entry.getValue());
            }
        }
        
        // Sort locations for each name by line offset, then by char offset
        for (List<Location> locations : aggregatedResults.values()) {
            locations.sort(Comparator
                .comparingInt(Location::lineOffset)
                .thenComparingInt(Location::charOffset));
        }
        
        return aggregatedResults;
    }
    
    /**
     * Prints the aggregated results in the required format.
     * Example: Timothy --> [[lineOffset=13000, charOffset=19775], [lineOffset=13000, charOffset=42023]]
     * 
     * @param aggregatedResults The combined results to print
     */
    public void printResults(Map<String, List<Location>> aggregatedResults) {
        if (aggregatedResults.isEmpty()) {
            System.out.println("No matches found.");
            return;
        }
        
        // Sort names alphabetically for consistent output
        List<String> sortedNames = new ArrayList<>(aggregatedResults.keySet());
        Collections.sort(sortedNames);
        
        for (String name : sortedNames) {
            List<Location> locations = aggregatedResults.get(name);
            System.out.println(name + " --> " + locations);
        }
    }
    
    /**
     * Convenience method to aggregate and print results in one call.
     * 
     * @param matcherResults List of results from individual matchers
     */
    public void aggregateAndPrint(List<Map<String, List<Location>>> matcherResults) {
        Map<String, List<Location>> aggregated = aggregate(matcherResults);
        printResults(aggregated);
    }
}

