package scrabble.service;

/**
 * Represents the result of a high-level game action (play, pass, exchange).
 */
public record ActionResult(boolean ok, String message, int delta) {
    public static ActionResult valid(String msg, int delta) { return new ActionResult(true, msg, delta); }
    public static ActionResult invalid(String msg) { return new ActionResult(false, msg, 0); }
}
