package scrabble.util;

import java.util.Scanner;

/**
 * Singleton wrapper for a single shared {@link Scanner} instance
 * bound to System.in.
 * <p>
 * Use this class instead of creating new Scanners throughout
 * your program. Prevents resource leaks and Scanner/Stream
 * contention.
 *
 * <pre>
 * InputScanner in = InputScanner.getInstance();
 * String name = in.nextLine();
 * int age = in.nextInt();
 * </pre>
 */
public final class InputScanner {

    // The one and only instance (eager initialization is safe here).
    private static final InputScanner INSTANCE = new InputScanner();

    // Backing Scanner tied to System.in
    private final Scanner scanner;

    /**
     * Private constructor to prevent external instantiation.
     */
    private InputScanner() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Access point for the singleton instance.
     *
     * @return the single InputScanner
     */
    public static InputScanner getInstance() {
        return INSTANCE;
    }

    /**
     * Expose scanner methods as needed.
     * You can add more delegate methods if you want convenience.
     */

    public String nextLine() {
        return scanner.nextLine();
    }

    public int nextInt() {
        return scanner.nextInt();
    }

    public double nextDouble() {
        return scanner.nextDouble();
    }

    public boolean hasNext() {
        return scanner.hasNext();
    }

    public boolean hasNextLine() { return scanner.hasNextLine(); }

    public void close() {
        // intentionally empty to avoid closing System.in
    }
}

