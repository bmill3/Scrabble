package scrabble.model;

import scrabble.model.dto.Coord;

import java.util.List;

/**
 * Letters on a board snapshot (A or B)
 */
public interface Letters {
    int N();
    boolean has(int r, int c);
    char at(int r, int c);      //pre: has(r, c)
}
