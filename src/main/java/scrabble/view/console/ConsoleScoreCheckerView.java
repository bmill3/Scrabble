package scrabble.view.console;

import scrabble.util.BoardParser;
import scrabble.util.InputScanner;
import scrabble.viewmodel.common.ScoreReportViewModel;
import scrabble.viewmodel.scorechecker.ScoreCheckerViewModel;

import java.util.List;

public final class ConsoleScoreCheckerView {
    private final InputScanner in;
    private final ScoreCheckerViewModel vm;

    public ConsoleScoreCheckerView(InputScanner in, ScoreCheckerViewModel vm) {
        this.in = in;
        this.vm = vm;
    }

    public void run() {
        while (in.hasNextLine()) {
            // read original
            BoardParser p1 = new BoardParser(in);
            try { p1.setInitialBoardConfig(); }
            catch (IllegalArgumentException e) { break; }
            p1.setAllRowsHavePairedStringElements();
            List<String[]> original = p1.getAllRowsHavePairedStringElements();

            // read result
            BoardParser p2 = new BoardParser(in);
            p2.setInitialBoardConfig();
            p2.setAllRowsHavePairedStringElements();
            List<String[]> result = p2.getAllRowsHavePairedStringElements();

            // render like before
            System.out.println("original board:");
            printGrid(original);
            System.out.println("result board:");
            printGrid(result);

            ScoreReportViewModel r = vm.evaluate(original, result);

            if (r.incompatibilityLine() != null) {
                if (r.placementLine() != null) {
                    System.out.println(r.placementLine());
                }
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
            if (r.legal() && r.score() != null) {
                System.out.println("score is " + r.score());
            }
            System.out.println();
        }
    }

    private static void printGrid(List<String[]> grid) {
        for (String[] row : grid) {
            for (int c = 0; c < row.length; c++) {
                System.out.print(row[c]);
                if (c < row.length - 1) System.out.print(" ");
            }
            System.out.println();
        }
    }
}
