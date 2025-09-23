package scrabble.model.dto;

public record ValidationResult(boolean ok, String reason, int pendingScore) { }
