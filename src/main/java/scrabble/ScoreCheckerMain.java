package scrabble;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;

public class ScoreCheckerMain {
    public static void main(String[] args) {
        String filePath = args[0];              // file path for the dictionary should be given via CLI at runtime
        Set<String> words = new TreeSet<>();    // no duplicates within any dictionary

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                words.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            e.printStackTrace();
        }

        // test printing
        for (String word : words) {
            System.out.println(word);
        }
    }
}
