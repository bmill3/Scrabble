package scrabble.model;

/**
 * Implementation for the Trie (a.k.a. Prefix Tree) data structure.
 * <p>
 * Resources Used:
 * - <a href="https://en.wikipedia.org/wiki/Trie">...</a>
 * - <a href="https://www.geeksforgeeks.org/dsa/trie-insert-and-search/">...</a>
 */
public final class Trie {
    Node root;

    public Trie() { root = new Node(); }

    /**
     * Insertion is guided by using the character sets as indexes
     * to the children array until the last character of the word
     * has been reached.
     * <p>
     * Time Complexity: O(n) where n is the length of the word inserted
     * @param word to be inserted into the Trie.
     */
    public void insert(String word) {
        Node currentNode = root;
        for (char c : word.toCharArray()) {
            // check existing node for currentNode char in Trie
            if (currentNode.children[c - 'a'] == null) {
                currentNode.children[c - 'a'] = new Node();
            }
            currentNode = currentNode.children[c - 'a'];
        }
        currentNode.isWord = true;
    }

    /**
     * Similar to the insert operation but only compares the chars and moves
     * down. The search will terminate due to the following cases.
     * <p>
     * Case 1: End of a word.
     * <p>
     * Case 2: Lack of a key in the Trie.
     * <p/>
     * Time Complexity: O(n) where n is the length of the word to search.
     * @param word to be searched for within the Trie.
     * @return true if the word exists && `isWord` == true, otherwise false.
     */
    public boolean search(String word) {
        Node currentNode = root;
        for (char c : word.toCharArray()) {
            if (currentNode.children[c - 'a'] == null) {
                return false;
            }
            // move currentNode to the existing node for the current char
            currentNode = currentNode.children[c - 'a'];
        }
        return currentNode.isWord;
    }

    /**
     * Similar to searching for a word but isPrefix doesn't need to reach the end
     * of the word. We stop as soon as the end of the prefix has been reached.
     * <p>
     * Time Complexity: O(n) where n is the length of the prefix to search.
     * @param prefix to be searched for within the Trie.
     * @return true if no missing chars were encountered, otherwise false.
     */
    public boolean isPrefix(String prefix) {
        Node currentNode = root;
        for (char c : prefix.toCharArray()) {
            int idx = Character.getNumericValue(c);
            if (currentNode.children[idx] == null) {
                return false;
            }
            currentNode = currentNode.children[idx];
        }
        return true;
    }
}
