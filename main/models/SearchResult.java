package models;

/** A matching document, where its first match starts, and the snippet around it. */
public record SearchResult(Document document, int firstMatchIndex, String snippet) {
}
