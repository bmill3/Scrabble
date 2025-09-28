package scrabble.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;

public class Dictionary {
    private final String filePath;
    private final Set<String> words = new TreeSet<>();

    public Dictionary(String filePath) {
        this.filePath = filePath;
    }

    public boolean containsWord(String word) {
        return words.contains(word);
    }

    public void setWords() {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                words.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
