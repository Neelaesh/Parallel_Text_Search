# BigID Text Scanner

A concurrent Java application that searches for specific strings (names) in large text files using multiple threads.

## Overview

This application demonstrates a multi-threaded approach to text searching, designed to efficiently process large text files by:
1. Reading the file in chunks (default: 1000 lines per chunk)
2. Processing each chunk concurrently using separate matcher threads
3. Aggregating results from all matchers
4. Printing the final results with location information

## Architecture

The application consists of three main modules:

### 1. Main Module (`TextScanner.java`)
- Reads large text files in configurable chunks
- Manages a thread pool for concurrent processing
- Coordinates matchers and aggregator

### 2. Matcher Module (`TextMatcher.java`)
- Runs as a separate thread (implements `Callable`)
- Searches for all configured names in a text chunk
- Returns a map of found names to their locations

### 3. Aggregator Module (`ResultAggregator.java`)
- Combines results from all matchers
- Sorts locations by line and character offset
- Prints results in the required format

## Output Format

```
Name --> [[lineOffset=X, charOffset=Y], [lineOffset=X2, charOffset=Y2], ...]
```

Example:
```
Timothy --> [[lineOffset=13000, charOffset=19775], [lineOffset=13000, charOffset=42023]]
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Building the Project

```bash
mvn clean compile
```

## Running the Application

### Using Maven
```bash
mvn exec:java -Dexec.mainClass="com.bigid.scanner.Main"
```

### Using Java directly
```bash
mvn clean package
java -cp target/classes com.bigid.scanner.Main
```

## Configuration

The `TextScanner` class supports customization:

```java
// Default configuration
TextScanner scanner = new TextScanner();

// Custom configuration
TextScanner scanner = new TextScanner(
    500,                    // chunk size (lines)
    8,                      // thread pool size
    Set.of("Alice", "Bob")  // custom names to search
);
```

## Default Names

The application searches for the 50 most common English first names:
```
James, John, Robert, Michael, William, David, Richard, Charles, Joseph, Thomas,
Christopher, Daniel, Paul, Mark, Donald, George, Kenneth, Steven, Edward, Brian,
Ronald, Anthony, Kevin, Jason, Matthew, Gary, Timothy, Jose, Larry, Jeffrey,
Frank, Scott, Eric, Stephen, Andrew, Raymond, Gregory, Joshua, Jerry, Dennis,
Walter, Patrick, Peter, Harold, Douglas, Henry, Carl, Arthur, Ryan, Roger
```

## Edge Cases Handled

1. **Empty input** - Returns empty results gracefully
2. **No matches** - Prints "No matches found"
3. **Multiple matches on same line** - All occurrences are recorded
4. **Names at line boundaries** - Start/end of lines handled correctly
5. **Single line input** - Works with minimal input
6. **Custom name sets** - Configurable search terms
7. **Substring matches** - Names found within larger words (e.g., "Mark" in "Marksman")

## Flow Diagram

```mermaid
flowchart TD
    subgraph Input
        A[📄 Input File<br/>big.txt / URL]
    end

    subgraph MainModule["Main Module (TextScanner)"]
        B[Read File in Chunks<br/>1000 lines each]
        C[Create Thread Pool]
    end

    subgraph ThreadPool["Concurrent Thread Pool"]
        D1[🔍 TextMatcher<br/>Chunk 1]
        D2[🔍 TextMatcher<br/>Chunk 2]
        D3[🔍 TextMatcher<br/>Chunk 3]
        DN[🔍 TextMatcher<br/>Chunk N]
    end

    subgraph Results["Results Collection"]
        E1["Map&lt;Name, Locations&gt;"]
        E2["Map&lt;Name, Locations&gt;"]
        E3["Map&lt;Name, Locations&gt;"]
        EN["Map&lt;Name, Locations&gt;"]
    end

    subgraph Aggregation["Aggregator Module"]
        F[🔗 ResultAggregator<br/>Merge & Sort Results]
    end

    subgraph Output
        G[📊 Print Results<br/>Name → Locations]
    end

    A --> B
    B --> C
    C --> D1 & D2 & D3 & DN
    D1 --> E1
    D2 --> E2
    D3 --> E3
    DN --> EN
    E1 & E2 & E3 & EN --> F
    F --> G
```

### Sequence Diagram

```mermaid
sequenceDiagram
    participant Main as Main
    participant Scanner as TextScanner
    participant Pool as ThreadPool
    participant Matcher as TextMatcher(s)
    participant Agg as ResultAggregator

    Main->>Scanner: scanFromUrl(url)
    Scanner->>Scanner: Read file in chunks

    loop For each chunk
        Scanner->>Pool: submit(TextMatcher)
        Pool->>Matcher: Execute in parallel
        Matcher->>Matcher: Search for names
        Matcher-->>Pool: Map of Name to Locations
    end

    Scanner->>Pool: Wait for all futures
    Pool-->>Scanner: List of results
    Scanner->>Agg: aggregate(results)
    Agg->>Agg: Merge and sort
    Agg-->>Scanner: Combined results
    Scanner-->>Main: Final results
    Main->>Main: Print results
```

## Project Structure

```
Pet2/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── bigid/
                    └── scanner/
                        ├── Main.java              # Entry point with samples
                        ├── TextScanner.java       # Main orchestration module
                        ├── aggregator/
                        │   └── ResultAggregator.java
                        ├── matcher/
                        │   └── TextMatcher.java
                        └── model/
                            └── Location.java
```

## License

This project was created as a technical assessment for BigID.

