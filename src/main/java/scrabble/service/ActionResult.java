package scrabble.service;

/**
 * Represents the result of a high-level game action (play, pass, exchange).
 *
 * @param ok       true if the action succeeded
 * @param message  short status or reason string for the UI
 */
public record ActionResult(boolean ok, String message) { }
