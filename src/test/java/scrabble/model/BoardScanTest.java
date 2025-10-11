//package scrabble.model;
//
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import scrabble.model.dto.Coord;
//import scrabble.model.dto.Orientation;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class BoardScanTest {
//
//    private static TileGrid emptyGrid(int N) {
//        return new TileGrid(, N, );
//    }
//
//    private static void placeLetter(TileGrid g, int r, int c, char ch) {
//        g.grid[r][c] = ch;
//    }
//
//    private static void placeWordH(TileGrid g, int r, int cStart, String word) {
//        for (int i = 0; i < word.length(); i++) {
//            g.grid[r][cStart + i] = word.charAt(i);
//        }
//    }
//
//    private static void placeWordV(TileGrid g, int rStart, int c, String word) {
//        for (int i = 0; i < word.length(); i++) {
//            g.grid[rStart + i][c] = word.charAt(i);
//        }
//    }
//
//    private static List<Coord> coords(Coord... cs) {
//        return new ArrayList<>(Arrays.asList(cs));
//    }
//
//    private static Pair boardsWithDelta(int N, List<Coord> delta, String letters) {
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        for (int i = 0; i < N; i++) {
//            System.arraycopy(a.grid[i], 0, b.grid[i], 0, N);
//        }
//        for (int i = 0; i < delta.size(); i++) {
//            Coord p = delta.get(i);
//            b.grid[p.row()][p.col()] = letters.charAt(i);
//        }
//        return new Pair(a, b);
//    }
//
//    private record Pair(TileGrid a, TileGrid b) {}
//
//    @Test
//    void orientation_single_whenExactlyOneTile() {
//        // Arrange
//        int N = 7;
//        var a = emptyGrid(N);
//        var b = emptyGrid(N);
//        placeLetter(b, 3, 3, 'x');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        List<Coord> delta = scan.collectDeltaCoords();
//        Orientation o = scan.orientationOf(delta);
//
//        // Assert
//        assertEquals(1, delta.size());
//        assertEquals(Orientation.SINGLE, o);
//    }
//
//    @Test
//    void orientation_horizontal_whenAllSameRow() {
//        // Arrange
//        var p = boardsWithDelta(7, coords(new Coord(3,3), new Coord(3,4), new Coord(3,6)), "cax");
//        BoardScan scan = new BoardScan(p.a(), p.b());
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        Orientation o = scan.orientationOf(delta);
//
//        // Assert
//        assertEquals(Orientation.HORIZONTAL, o);
//    }
//
//    @Test
//    void orientation_vertical_whenAllSameColumn() {
//        // Arrange
//        var p = boardsWithDelta(7, coords(new Coord(1,5), new Coord(2,5), new Coord(6,5)), "dog");
//        BoardScan scan = new BoardScan(p.a(), p.b());
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        Orientation o = scan.orientationOf(delta);
//
//        // Assert
//        assertEquals(Orientation.VERTICAL, o);
//    }
//
//    @Test
//    void orientation_invalid_whenLShapedOrScattered() {
//        // Arrange
//        var p = boardsWithDelta(7, coords(new Coord(1,1), new Coord(2,2)), "xy");
//        BoardScan scan = new BoardScan(p.a(), p.b());
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        Orientation o = scan.orientationOf(delta);
//
//        // Assert
//        assertEquals(Orientation.INVALID, o);
//    }
//
//    @Test
//    void contiguous_true_whenExistingLettersFillGapsInResultSpan() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeLetter(a, 3, 3, 'a');
//        placeLetter(a, 3, 5, 't');
//        for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//        placeLetter(b, 3, 2, 'c');
//        placeLetter(b, 3, 4, 'r');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        boolean contiguous = scan.isContiguousOnResult(delta);
//
//        // Assert
//        assertEquals(Orientation.HORIZONTAL, scan.orientationOf(delta));
//        assertTrue(contiguous);
//    }
//
//    @Test
//    void contiguous_false_whenHoleInResultSpan() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeLetter(b, 3, 2, 'c');
//        placeLetter(b, 3, 4, 't');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        boolean contiguous = scan.isContiguousOnResult(delta);
//
//        // Assert
//        assertEquals(Orientation.HORIZONTAL, scan.orientationOf(delta));
//        assertFalse(contiguous);
//    }
//
//    @Test
//    void primaryWordForDelta_extendsThroughExistingLetters_horizontal() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeLetter(a, 3, 3, 'a');
//        placeLetter(a, 3, 5, 't');
//        for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//        placeLetter(b, 3, 4, 'r');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        String primary = scan.primaryWordForDelta(delta);
//
//        // Assert
//        assertEquals(Orientation.SINGLE, scan.orientationOf(delta));
//        assertEquals("art", primary);
//    }
//
//    @Test
//    void primaryWordForDelta_vertical_case() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeLetter(a, 2, 4, 'o');
//        placeLetter(a, 4, 4, 's');
//        for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//        placeLetter(b, 3, 4, 'x');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        String primary = scan.primaryWordForDelta(delta);
//
//        // Assert
//        assertEquals(Orientation.SINGLE, scan.orientationOf(delta));
//        assertEquals("oxs", primary);
//    }
//
//    @Test
//    void crossWordsForDelta_collectsAllPerpendicularWords_lengthGte2Only() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeWordH(a, 3, 3, "cat");
//        placeLetter(a, 1, 5, 'e');
//        for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//        placeWordV(b, 0, 6, "dogs");
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//        String primary = scan.primaryWordForDelta(delta);
//        var crosses = scan.crossWordsForDelta(delta);
//
//        // Assert
//        assertEquals(Orientation.VERTICAL, scan.orientationOf(delta));
//        assertEquals("dogs", primary);
//        assertTrue(crosses.contains("eo"));
//        assertTrue(crosses.contains("cats"));
//        assertTrue(crosses.stream().allMatch(w -> w.length() >= 2));
//    }
//
//    @Test
//    void touchesExisting_true_whenAnyDeltaAdjacentToOriginalLetter() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeLetter(a, 3, 3, 'a');
//        for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//        placeLetter(b, 3, 4, 'b');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        boolean touches = scan.touchesExisting(scan.collectDeltaCoords());
//
//        // Assert
//        assertTrue(touches);
//    }
//
//    @Test
//    void touchesExisting_false_whenNoAdjacency() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeLetter(a, 0, 0, 'a');
//        for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//        placeLetter(b, 6, 6, 'b');
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        boolean touches = scan.touchesExisting(scan.collectDeltaCoords());
//
//        // Assert
//        assertFalse(touches);
//    }
//
//    @Test
//    void wordPassingThrough_horizontalAndVertical() {
//        // Arrange
//        int N = 7;
//        TileGrid a = emptyGrid(N);
//        TileGrid b = emptyGrid(N);
//        placeWordH(b, 2, 2, "hello");
//        b.grid[0][4] = 'h';
//        b.grid[1][4] = 'i';
//        b.grid[2][4] = 'l';
//        BoardScan scan = new BoardScan(a, b);
//
//        // Act
//        String horizontal = scan.wordPassingThrough(2,4, 0,1);
//        String vertical = scan.wordPassingThrough(1,4, 1,0);
//
//        // Assert
//        assertEquals("hello", horizontal);
//        assertEquals("hil", vertical);
//    }
//
//    @Test
//    void collectDeltaCoords_detectsNewTiles() {
//        // Arrange
//        var p = boardsWithDelta(7, coords(new Coord(1,1), new Coord(1,2), new Coord(1,3)), "abc");
//        BoardScan scan = new BoardScan(p.a(), p.b());
//
//        // Act
//        var delta = scan.collectDeltaCoords();
//
//        // Assert
//        assertEquals(3, delta.size());
//        assertTrue(delta.contains(new Coord(1,1)));
//        assertTrue(delta.contains(new Coord(1,2)));
//        assertTrue(delta.contains(new Coord(1,3)));
//    }
//
//    @Test
//    void sortedDeltaLinear_ordersByAxis() {
//        // Arrange
//        var pH = boardsWithDelta(7, coords(new Coord(2,5), new Coord(2,3), new Coord(2,4)), "xyz");
//        var scanH = new BoardScan(pH.a(), pH.b());
//        var pV = boardsWithDelta(7, coords(new Coord(5,2), new Coord(3,2), new Coord(4,2)), "qwe");
//        var scanV = new BoardScan(pV.a(), pV.b());
//
//        // Act
//        var sortedH = scanH.sortedDeltaLinear(scanH.collectDeltaCoords());
//        var sortedV = scanV.sortedDeltaLinear(scanV.collectDeltaCoords());
//
//        // Assert
//        assertEquals(List.of(new Coord(2,3), new Coord(2,4), new Coord(2,5)), sortedH);
//        assertEquals(List.of(new Coord(3,2), new Coord(4,2), new Coord(5,2)), sortedV);
//    }
//
//    @Nested
//    class SingleTileBehavior {
//
//        @Test
//        void singleTile_primaryCanBeChosenByLongestAxis() {
//            // Arrange
//            int N = 7;
//            TileGrid a = emptyGrid(N);
//            TileGrid b = emptyGrid(N);
//            placeWordH(a, 3, 3, "at");
//            for (int r = 0; r < N; r++) System.arraycopy(a.grid[r], 0, b.grid[r], 0, N);
//            placeLetter(b, 3, 5, 'c');
//            BoardScan scan = new BoardScan(a, b);
//
//            // Act
//            var delta = scan.collectDeltaCoords();
//            Orientation o = scan.orientationOf(delta);
//            String horizontal = scan.wordPassingThrough(3,5, 0,1);
//            String vertical = scan.wordPassingThrough(3,5, 1,0);
//
//            // Assert
//            assertEquals(1, delta.size());
//            assertEquals(Orientation.SINGLE, o);
//            assertEquals("atc", horizontal);
//            assertEquals("c", vertical);
//        }
//    }
//}
