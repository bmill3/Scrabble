//package scrabble.model;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import scrabble.util.TileSet;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class CrossChecksTest {
//
//    private Trie trie;
//    private CrossChecks cc;
//
//    @BeforeEach
//    void setUp() throws Exception {
//        TileSet tiles = TileSet.fromFile();
//        trie = new Trie(tiles);
//        trie.insert("ab");
//        trie.insert("ace");
//        trie.insert("ba");
//        trie.insert("troolie");
//        cc = new CrossChecks(trie);
//    }
//
//    @Test
//    @DisplayName("Returns true when the bigram exists directly (a→b present via \"ab\")")
//    void crossCheckSingleSpace_true_whenEdgeExists() {
//        assertTrue(cc.crossCheckEmptyTileAboveExistingTile('a', 'b'));
//        assertTrue(cc.crossCheckEmptyTileAboveExistingTile('t', 'r'));  // from "troolie"
//    }
//
//    @Test
//    @DisplayName("Returns false when the bigram does not exist (a→d absent)")
//    void crossCheckSingleSpace_false_whenEdgeMissing() {
//        assertFalse(cc.crossCheckEmptyTileAboveExistingTile('a', 'd')); // no 'ad' edge
//        assertFalse(cc.crossCheckEmptyTileAboveExistingTile('b', 'c')); // we have "ba", not "bc"
//    }
//
//    @Test
//    @DisplayName("Works for deeper paths too (o→o exists inside \"troolie\")")
//    void crossCheckSingleSpace_true_onDeeperInternalEdge() {
//        // ensure it can find an internal edge not at the first level
//        assertTrue(cc.crossCheckEmptyTileAboveExistingTile('o', 'o'));  // the double 'o' in troolie
//        assertTrue(cc.crossCheckEmptyTileAboveExistingTile('l', 'i'));  // later in the same word
//        assertFalse(cc.crossCheckEmptyTileAboveExistingTile('r', 'l')); // r→o exists, r→l does not
//    }
//}
