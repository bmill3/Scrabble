package scrabble.view.console;

import scrabble.util.BoardParser;
import scrabble.util.InputScanner;
import scrabble.viewmodel.common.ScoreReportViewModel;
import scrabble.viewmodel.scorechecker.ScoreCheckerViewModel;
import scrabble.service.SolverService;

import java.util.List;

public final class ConsoleSolverView {
    private final InputScanner in;
    private final ScoreCheckerViewModel scoreVm;
    private final String rack;

    public ConsoleSolverView(InputScanner in, ScoreCheckerViewModel scoreVm, String rack) {
        this.in = in;
        this.scoreVm = scoreVm;
        this.rack = rack;
    }

    public void run() {
        // read a single board from stdin (same as in `ConsoleScoreCheckerView.run()` just without two players)
        BoardParser p = new BoardParser(in);
        try { p.setInitialBoardConfig(); }
        catch (IllegalArgumentException e) {
            System.err.println("No board found on stdin.");
            return;
        }
        p.setAllRowsHavePairedStringElements();
        List<String[]> original = p.getAllRowsHavePairedStringElements();

        // find best move + result board (or empty)
        var result = SolverService.solveSingleTile(original, rack, scoreVm.dictionary());

        System.out.println("original board:");
        printGrid(original);

        System.out.println("result board:");
        printGrid(result.resultBoardTokens());

        // reuse your existing formatting contract via ScoreCheckerService path
        ScoreReportViewModel r = result.report();
        if (r.incompatibilityLine() != null) {
            if (r.placementLine() != null) System.out.println(r.placementLine());
            System.out.println(r.incompatibilityLine());
            System.out.println();
            return;
        }
        if (r.emptyPlay()) {
            System.out.println("play is empty");
            System.out.println("play is not legal");
            System.out.println();
            return;
        }
        System.out.println(r.placementLine());
        System.out.println(r.legal() ? "play is legal" : "play is not legal");
        if (r.legal() && r.score() != null) {
            System.out.println("score is " + r.score());
        }
        System.out.println();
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
