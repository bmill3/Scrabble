package scrabble.model;

import scrabble.util.*;

import java.util.List;

public class Board {
    private final BoardParser parser;
    private final List<String[]> rawBoard;

    public Board(BoardParser parser) {
        this.parser = parser;
        this.parser.setInitialBoardConfig();
        this.parser.setAllRowsHavePairedStringElements();
        this.rawBoard = this.parser.getAllRowsHavePairedStringElements();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.rawBoard.size(); i++) {
            for (int j = 0; j < this.rawBoard.get(i).length; j++) {
                sb.append(this.rawBoard.get(i)[j]);
                if (j < this.rawBoard.get(i).length - 1) {
                    sb.append(" ");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
