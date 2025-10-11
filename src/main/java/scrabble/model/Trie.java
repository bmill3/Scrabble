package scrabble.model;

import scrabble.util.TileSet;
import java.util.Locale;

public final class Trie {
    private static final int ALPHA = 26;

    /**
     * Nested Trie Cursor class for advancing by one letter and
     * iterating children nodes without re-walking strings.
     * */
    public static final class Cursor {
        private Node node;

        private Cursor(Node n) {
            this.node = n;
        }

        public boolean isWord() { return node.isWord; }

        public Cursor next(char raw) {
            char c = Character.toLowerCase(raw);
            int i = c - 'a';
            if (i < 0 || i >= ALPHA) return null;
            Node child = node.child[i];
            return (child == null) ? null : new Cursor(child);
        }

        /** Iterate available next letters from this node. */
        public Iterable<Character> letters() {
            java.util.ArrayList<Character> out = new java.util.ArrayList<>(4);
            for (int i = 0; i < ALPHA; i++) if (node.child[i] != null) out.add((char)('a'+i));
            return out;
        }
    }
    public Cursor root() { return new Cursor(root); }

    /** Static final Node class for the prefix tree. */
    private static final class Node {
        final Node[] child = new Node[ALPHA];
        boolean isWord;
        final char ch;
        final int points;  // cached base points for this letter

        Node(char ch, int points) {
            this.ch = ch;
            this.points = points;
        }
    }

    private final Node root = new Node('\0', 0);
    private final TileSet tiles;

    public Trie(TileSet tiles) { this.tiles = tiles; }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }

    private static int idx(char c) { return c - 'a'; }

    public void insert(String raw) {
        String w = norm(raw);
        if (w.isEmpty()) return;
        Node cur = root;
        for (char c : w.toCharArray()) {
            int i = idx(c);
            if (cur.child[i] == null) {
                cur.child[i] = new Node(c, tiles.pointOf(c)); // points from tileset, counts ignored
            }
            cur = cur.child[i];
        }
        cur.isWord = true;
    }

    public boolean contains(String raw) {
        Node n = walk(norm(raw));
        return n != null && n.isWord;
    }

    public boolean isPrefix(String raw) {
        return walk(norm(raw)) != null;
    }

    private Node walk(String s) {
        Node cur = root;
        for (int k = 0; k < s.length(); k++) {
            int i = idx(s.charAt(k));
            if (i < 0 || i >= ALPHA || cur.child[i] == null) return null;
            cur = cur.child[i];
        }
        return cur;
    }

    /** Returns per-letter base points for this word (from trie nodes) if the word exists, else null. */
    public int[] letterPointsOf(String raw) {
        String w = norm(raw);
        if (w.isEmpty()) return null;
        Node cur = root;
        int[] pts = new int[w.length()];
        for (int pos = 0; pos < w.length(); pos++) {
            int i = idx(w.charAt(pos));
            if (i < 0 || i >= ALPHA || cur.child[i] == null) return null;
            cur = cur.child[i];
            pts[pos] = cur.points; // cached per-letter value from node
        }
        return cur.isWord ? pts : null;
    }
}
