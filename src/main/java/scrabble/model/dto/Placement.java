package scrabble.model.dto;

import java.util.List;

public record Placement(List<PlacedTile> t, Orientation o) { }
