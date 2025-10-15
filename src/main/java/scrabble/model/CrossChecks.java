package scrabble.model;

import scrabble.model.Trie;

import java.util.List;

public final class CrossChecks {
    Trie t;
    public CrossChecks(Trie trie) { this.t = trie; }

    public static int[][] buildForAcross(TileGrid g, Trie t) {
        //TODO: implement me
        return null;
    }

    /** 26-bit masks: bit k set <-> letter ('a'+k) allowed at (r,c) for ACROSS plays. */
//    public static int[][] buildForAcross(TileGrid board, Dictionary dict) {
//        int n = board.getDimension();
//        int[][] mask = new int[n][n];
//        int FULL = (1 << 26) - 1;
//
//        for (int r = 0; r < n; r++) {
//            for (int c = 0; c < n; c++) {
//                if (board.hasLetter(r, c)) { mask[r][c] = 0; continue; } // occupied
//                // collect contiguous vertical letters above/below
//                StringBuilder above = new StringBuilder();
//                int rr = r - 1;
//                while (rr >= 0 && board.hasLetter(rr, c)) { above.insert(0, board.getLetter(rr, c)); rr--; }
//                StringBuilder below = new StringBuilder();
//                rr = r + 1;
//                while (rr < n && board.hasLetter(rr, c)) { below.append(board.getLetter(rr, c)); rr++; }
//
//                if (above.length() == 0 && below.length() == 0) {
//                    mask[r][c] = FULL; // trivial cross-check: no vertical word formed
//                } else {
//                    int m = 0;
//                    for (int k = 0; k < 26; k++) {
//                        char ch = (char) ('a' + k);
//                        String cand = above.toString() + ch + below.toString();
//                        if (dict.containsWord(cand)) m |= (1 << k);
//                    }
//                    mask[r][c] = m;
//                }
//            }
//        }
//        return mask;
//    }

    public boolean crossCheckEmptyTileAboveExistingTile(char c, char k) {
        int height = t.getHeight();
        for (int level = 0; level <= height; level++ ) {
            List<Trie.Node> nodes = t.getNodesAtLevel(level);               // all nodes within a level
            for (int node = 1; node < nodes.size(); node++) {               // traverse each node within a level of nodes
                if ((c == nodes.get(node).ch) && (level + 1 <= height)) {        // there exists a level of nodes below the current and a level of nodes below the current level of nodes
                        level++;                                            // step down the tree towards leaf nodes
                        nodes.clear();
                        nodes = t.getNodesAtLevel(level);
                        for (int j = 0; j < t.getNodesAtLevel(level).size(); j++) {     // traverse each node within a level below the current node who's char matched the char given by the computer players tray.
                            if (k == nodes.get(j).ch) {                                 // found a
                                return true;
                            }
                        }
                    }
            }
        }
        return false;
    }

    public boolean crossCheckEmptyTileBelowExistingTile(char c, char k) {
        int height = t.getHeight();
        for (int level = 0; level < height; level++ ) {
            List<Trie.Node> nodes = t.getNodesAtLevel(level);
        }
        return false;
        // TODO: Implement me
    }

    /** Anchor if empty AND has existing letter to the left or right. */
    public static boolean[][] anchorsForRow(TileGrid board) {
        int n = board.getDimension();
        boolean[][] a = new boolean[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (board.hasLetter(r, c)) continue;
                boolean left  = (c > 0   && board.hasLetter(r, c-1));
                boolean right = (c+1<n   && board.hasLetter(r, c+1));
                a[r][c] = left || right;
            }
        }
        return a;
    }
}
