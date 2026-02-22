package com.bigid.scanner.model;

/**
 * Represents a location where a match was found in the text.
 * 
 * @param lineOffset The line number in the original file (1-based)
 * @param charOffset The character position within the line where the match starts (0-based)
 */
public record Location(int lineOffset, int charOffset) {
    
    @Override
    public String toString() {
        return "[lineOffset=" + lineOffset + ", charOffset=" + charOffset + "]";
    }
}

