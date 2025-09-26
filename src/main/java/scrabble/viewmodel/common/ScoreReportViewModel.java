package scrabble.viewmodel.common;

public record ScoreReportViewModel(
        String incompatibilityLine,     // null if compatible e.g., "Incompatible boards: multiplier mismatch at (0, 7)"
        boolean emptyPlay,              // true -> print "play is empty", false -> "play is not legal"
        String placementLine,           // e.g., "play is d at (0, 6), o at (1, 6), ..."
        boolean legal,                  // true -> print "play is legal"
        Integer score                   // when legal, print "score is <score>"
) { }
