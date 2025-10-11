package scrabble.model;

public final class CrossChecks {
    /** 26-bit masks: bit k set <-> letter ('a'+k) allowed at (r,c) for ACROSS plays. */
    public static int[][] buildForAcross(TileGrid board, Dictionary dict) {
        int n = board.getDimension();
        int[][] mask = new int[n][n];
        int FULL = (1 << 26) - 1;

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (board.hasLetter(r, c)) { mask[r][c] = 0; continue; } // occupied
                // collect contiguous vertical letters above/below
                StringBuilder above = new StringBuilder();
                int rr = r - 1;
                while (rr >= 0 && board.hasLetter(rr, c)) { above.insert(0, board.getLetter(rr, c)); rr--; }
                StringBuilder below = new StringBuilder();
                rr = r + 1;
                while (rr < n && board.hasLetter(rr, c)) { below.append(board.getLetter(rr, c)); rr++; }

                if (above.length() == 0 && below.length() == 0) {
                    mask[r][c] = FULL; // trivial cross-check: no vertical word formed
                } else {
                    int m = 0;
                    for (int k = 0; k < 26; k++) {
                        char ch = (char) ('a' + k);
                        String cand = above.toString() + ch + below.toString();
                        if (dict.containsWord(cand)) m |= (1 << k);
                    }
                    mask[r][c] = m;
                }
            }
        }
        return mask;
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
