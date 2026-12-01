package controllers;

/**
 * Builds the snippet shown next to a search result (S-7): up to 40 characters before the match,
 * the match itself, and up to 40 characters after it, taken from the original text.
 */
public final class SnippetBuilder {

    /** How many characters to show on each side of the match. */
    public static final int CONTEXT = 40;

    private SnippetBuilder() {
    }

    /**
     * The snippet around the match that starts at {@code matchStart} and is {@code matchLength} long.
     * Line breaks and tabs become spaces (one for one), so the snippet fits on one line.
     */
    public static String build(String text, int matchStart, int matchLength) {
        int from = Math.max(0, matchStart - CONTEXT);
        int to = Math.min(text.length(), matchStart + matchLength + CONTEXT);
        return text.substring(from, to).replace('\r', ' ').replace('\n', ' ').replace('\t', ' ');
    }
}
