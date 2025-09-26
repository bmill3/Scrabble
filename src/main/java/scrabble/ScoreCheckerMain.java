package scrabble;

import scrabble.model.Dictionary;
import scrabble.service.ScoreCheckerService;
import scrabble.util.BoardParser;
import scrabble.util.InputScanner;
import scrabble.viewmodel.common.ScoreReportViewModel;

import java.util.List;

public class ScoreCheckerMain {
    public static void main(String[] args) {
        String filePath = args[0];

        Dictionary dictionary = new Dictionary(filePath);
        dictionary.setWords();

        InputScanner in = InputScanner.getInstance();

        while (in.hasNextLine()) {
            // parse original
            BoardParser p1 = new BoardParser(in);
            try {
                p1.setInitialBoardConfig();
            } catch (IllegalArgumentException e) {
                break;  // no more boards
            }
            p1.setAllRowsHavePairedStringElements();
            List<String[]> original = p1.getAllRowsHavePairedStringElements();

            // parse result (must be same-sized)
            BoardParser p2 = new BoardParser(in);
            p2.setInitialBoardConfig();
            p2.setAllRowsHavePairedStringElements();
            List<String[]> result = p2.getAllRowsHavePairedStringElements();

            // print exactly like example
            System.out.println("original board:f");
            printGrid(original);
            System.out.println("result board:");
            printGrid(result);

            ScoreReportViewModel r = ScoreCheckerService.evaluate(original, result, dictionary);

            if (r.incompatibilityLine() != null) {
                System.out.println(r.incompatibilityLine());
                System.out.println();
                continue;
            }

            if (r.emptyPlay()) {
                System.out.println("play is empty");
                System.out.println("play is not legal");
                System.out.println();
                continue;
            }

                System.out.println(r.placementLine());
                System.out.println(r.legal() ? "play is legal" : "play is not legal");
                if (Boolean.TRUE.equals(r.legal()) && r.score() != null) {
                    System.out.println("score is " + r.score());
                }
                System.out.println();
            }
        }

    private static void printGrid(List<String[]> grid) {
        for (String[] row : grid) {
            for (int c = 0; c < row.length; c++) {
                System.out.println(row[c]);
                if (c < row.length - 1) System.out.print(" ");
            }
            System.out.println();
        }
    }
}
