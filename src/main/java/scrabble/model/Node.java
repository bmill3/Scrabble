package scrabble.model;

public class Node {
    Node[] children;
    boolean isWord;

    public Node() {
        children = new Node[26];
        isWord = false;
    }
}
