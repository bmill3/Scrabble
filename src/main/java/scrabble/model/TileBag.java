package scrabble.model;

import scrabble.model.dto.Tile;
import scrabble.util.TileSet;

import java.util.*;

public final class TileBag {
    private final Deque<Tile> bag = new ArrayDeque<>();

    public TileBag(TileSet tileset) {
        for (char ch : tileset.letters()) {
            int points = tileset.pointOf(ch);
            int count  = tileset.countOf(ch);
            boolean blank = (ch == '*');
            for (int i = 0; i < count; i++) {
                bag.addLast(new Tile(ch, points, blank));
            }
        }
        shuffle();
    }

    public void shuffle() {
        List<Tile> tmp = new ArrayList<>(bag);
        Collections.shuffle(tmp);
        bag.clear();
        bag.addAll(tmp);
    }

    public boolean isEmpty() { return bag.isEmpty(); }
    public int size() { return bag.size(); }

    public Tile draw() { return bag.pollFirst(); }              // null if empty
    public List<Tile> draw(int k) {
        List<Tile> res = new ArrayList<>(k);
        for (int i = 0; i < k && !bag.isEmpty(); i++) res.add(draw());
        return res;
    }

    public void putBack(Tile t) { bag.addLast(t); }
    public void putBackAll(Collection<Tile> ts) { bag.addAll(ts); }
}

