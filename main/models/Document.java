package models;

import java.util.Comparator;

/** One imported document. Immutable. */
public final class Document {

    public static final Comparator<Document> BY_TITLE =
            Comparator.comparing(Document::getTitle, String.CASE_INSENSITIVE_ORDER);

    private final String title;
    private final String text;
    private final String lowerText;

    public Document(String title, String text) {
        this.title = title.trim();
        if (this.title.isEmpty()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        this.text = text;
        this.lowerText = lowerSameLength(text);
    }

    /**
     * Lowercases one char at a time. Unlike String.toLowerCase(), the result always has the
     * same length, so an index found in the lowercase text is also right in the original.
     */
    static String lowerSameLength(String s) {
        char[] chars = s.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            chars[i] = Character.toLowerCase(chars[i]);
        }
        return new String(chars);
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }

    public String getLowerText() {
        return lowerText;
    }
}
