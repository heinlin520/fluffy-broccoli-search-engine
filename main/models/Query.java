package models;

/** The search phrase. Trimmed at the ends only; spaces in the middle must match exactly. */
public final class Query {

    private final String phrase;
    private final String lowerPhrase;

    public Query(String phrase) {
        this.phrase = phrase.trim();
        if (this.phrase.isEmpty()) {
            throw new IllegalArgumentException("Search phrase must not be blank");
        }
        this.lowerPhrase = Document.lowerSameLength(this.phrase);
    }

    public String getPhrase() {
        return phrase;
    }

    public String getLowerPhrase() {
        return lowerPhrase;
    }
}
