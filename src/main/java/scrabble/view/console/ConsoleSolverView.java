package scrabble.view.console;

import scrabble.util.BoardParser;
import scrabble.util.InputScanner;
import scrabble.viewmodel.common.ScoreReportViewModel;
import scrabble.viewmodel.scorechecker.ScoreCheckerViewModel;
import scrabble.service.SolverService;

import java.io.IOException;
import java.util.List;

public final class ConsoleSolverView {
    private final InputScanner in;
    private final ScoreCheckerViewModel scoreVm;

    public ConsoleSolverView(InputScanner in, ScoreCheckerViewModel scoreVm) {
        this.in = in;
        this.scoreVm = scoreVm;
    }

    public void run() {
        BoardParser parser = new BoardParser(in);
        boolean processedAny = false;

        while (true) {
            try {
                parser.setInitialBoardConfig();
                parser.setAllRowsHavePairedStringElements();
            } catch (IllegalArgumentException e) {
                if (!processedAny) {
                    System.err.println("No board found on stdin.");
                }
                break;
            }

            List<String[]> original = parser.getAllRowsHavePairedStringElements();
            String rack = readNextRack();

            if (rack == null) {
                System.err.println("No rack line found after board.");
                break;
            }

            try {
                var result = SolverService.solveBestMove(original, rack, scoreVm.dictionary());

                System.out.println("Input Board:");
                printGrid(original);
                System.out.println("Tray: " + rack);

                ScoreReportViewModel r = result.report();
                if (r.legal() && r.score() != null && result.word() != null) {
                    System.out.println("Solution " + result.word() + " has " + r.score() + " points");
                } else {
                    System.out.println("No legal solution");
                }

                System.out.println("Solution Board:");
                printGrid(result.resultBoardTokens());
                System.out.println();

            } catch (IOException ioe) {
                System.err.println("Solver failed: " + ioe.getMessage());
            }

            processedAny = true;
        }
    }

    private String readNextRack() {
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (!line.trim().isEmpty()) {
                return line;
            }
        }
        return null;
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
