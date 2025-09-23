package com.example.eventchatbot;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileDataProcessor {

    //file paths
    private static final Path STOP_WORDS_FILE = Path.of("C:/Users/Ranjith/Downloads/stopwords.txt");
    private static final Path INPUT_FILE = Path.of("C:/Users/Ranjith/Downloads/moby.txt");
    private static final Path OUTPUT_FILE = Path.of("C:/Users/Ranjith/Downloads/report.txt");


    public static Set<String> loadStopWords() throws IOException {
        try (Stream<String> lines = Files.lines(STOP_WORDS_FILE)) {
            return lines.map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());
        }
    }

    public static void main(String[] args) throws IOException {

        long startTime = System.currentTimeMillis();
        Map<String, Long> freqMap = new HashMap<>();
        long totalCount = 0;

        //exclusion list
        Set<String> STOP_WORDS = loadStopWords();

        //Read file line by line
        try (Stream<String> lines = Files.lines(INPUT_FILE)) {
            for (String line : (Iterable<String>) lines::iterator) {
                String[] words = line.split("[^a-zA-Z]+"); // letters only

                for (String raw : words) {
                    if (raw.isBlank()) continue;

                    String word = normalizeWord(raw.toLowerCase());

                    if (word.isBlank()) continue;

                    totalCount++;

                    if (!STOP_WORDS.contains(word))
                        freqMap.merge(word, 1L, Long::sum);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }

        //Write results into output file
        try (BufferedWriter writer = Files.newBufferedWriter(OUTPUT_FILE)) {

            writer.write("Total Word Count: " + totalCount + "\n\n");

            writer.write("Top 5 Words:\n");
            freqMap.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                            .thenComparing(Map.Entry.comparingByKey()))
                    .limit(5)
                    .forEach(e -> {
                        try {
                            writer.write("  " + e.getKey() + " (" + e.getValue() + ")\n");
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                    });

            writer.write("\nUnique Words (Alphabetical Order, Top 50):\n");
            freqMap.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .limit(50)
                    .forEach(e -> {
                        try {
                            writer.write("  " + e.getKey() + " (" + e.getValue() + ")\n");
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                    });

        } catch (IOException e) {
            System.err.println("Error writing report: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();

        long durationMs = endTime - startTime;
        double durationSec = durationMs / 1000.0;

        System.out.println("Processing time: " + durationSec + " seconds");
    }

    private static String normalizeWord(String word) {
        // Remove possessive 's (example: teacher's -> teacher)
        if (word.endsWith("'s")) {
            word = word.substring(0, word.length() - 2);
        }
        // Remove single letters like "s"
        if (word.length() == 1) {
            return "";
        }
        return word;
    }
}
