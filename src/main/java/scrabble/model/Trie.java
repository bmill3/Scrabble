package scrabble.model;

import scrabble.util.TileSet;

import java.util.*;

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
    static final class Node {
        final Node[] child = new Node[ALPHA];
        boolean isWord;
        final char ch;
        final int points;  // cached base points for this letter

        public static char getNode(Node node) {
            return node.ch;
        }

        Node(char ch, int points) {
            this.ch = ch;
            this.points = points;
        }
    }

    private final Node root = new Node('\0', 0);
    private final TileSet tiles;

    public Trie(TileSet tiles) { this.tiles = tiles; }

    public int getHeight() {
        return height(root, 0);
    }

    public List<Node> getSubTree(Node n) {
        List<Node> validNodes = new ArrayList<>();
        for (int i = 0; i < n.child.length; i++) {
            if(n.child[i] != null) {
                validNodes.add(n.child[i]);
            }
        }
        //TODO: somehow adapt this method so that we're returning all the functionality of a node including it's
        // character value and children elements without breaking anything preexisting for prior jars
        return validNodes;
    }

    private static int height(Node n, int depth) {
        int best = n.isWord ? depth : 0;
        for (Node child : n.child) {
            if (child != null) {
                best = Math.max(best, height(child, depth + 1));
            }
        }
        return best;
    }

    public int getTotalNodes(int level) {
        if (level < 0) return 0;
        int currentLevel = 0;
        Queue<Node> q = new ArrayDeque<>();
        q.add(root);

        while (!q.isEmpty()) {
            int size = q.size(); // number of nodes at this level
            if (currentLevel == level) {
                return size;
            }
            for (int i = 0; i < size; i++) {
                Node node = q.poll();
                for (Node child : node.child) {
                    if (child != null) q.add(child);
                }
            }
            currentLevel++;
        }
        return 0; // deeper than trie height
    }

    public List<Node> getNodesAtLevel(int level) {
        if (level < 0) return java.util.List.of();

        int depth = 0;
        java.util.ArrayDeque<Node> q = new java.util.ArrayDeque<>();
        q.add(root);

        while (!q.isEmpty()) {
            int size = q.size();
            if (depth == level) {
                // return shallow copy of all nodes currently in the queue
                return new java.util.ArrayList<>(q);
            }

            for (int i = 0; i < size; i++) {
                Node n = q.poll();
                for (Node child : n.child) {
                    if (child != null) q.add(child);
                }
            }
            depth++;
        }
        return java.util.List.of(); // deeper than trie height
    }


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
