package controllers;

import java.util.Arrays;
import models.Document;
import models.Query;

/**
 * Finds a search phrase in a document: exact text, ignoring case (S-1 to S-5).
 * Uses the lowercase copies Document and Query already keep. They have the same length as the
 * original text, so every index returned here is also correct in Document.getText().
 * The phrase is plain text, never a regular expression.
 */
public final class PhraseMatcher {

    private PhraseMatcher() {
    }

    /** Where the first match starts, or -1 if the phrase is not in the document. */
    public static int firstMatch(Document doc, Query query) {
        return doc.getLowerText().indexOf(query.getLowerPhrase());
    }

    /** Where every match starts, left to right. Matches never overlap: "aa" in "aaaa" gives 0 and 2. */
    public static int[] findAll(Document doc, Query query) {
        String text = doc.getLowerText();
        String phrase = query.getLowerPhrase();
        int[] found = new int[8];
        int count = 0;
        int index = text.indexOf(phrase);
        while (index >= 0) {
            if (count == found.length) {
                found = Arrays.copyOf(found, count * 2);
            }
            found[count++] = index;
            index = text.indexOf(phrase, index + phrase.length());
        }
        return Arrays.copyOf(found, count);
    }
}
