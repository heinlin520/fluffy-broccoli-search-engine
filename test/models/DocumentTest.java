package models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DocumentTest {

    @Test
    void titleIsTrimmed() {
        assertEquals("My Notes", new Document("  My Notes ", "").getTitle());
    }

    @Test
    void blankTitleIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Document("   ", "text"));
    }

    @Test
    void lowerTextIsLowercase() {
        assertEquals("computer algorithm", new Document("t", "CoMpUtEr AlGoRiThM").getLowerText());
    }

    @Test
    void lowerTextHasSameLength() {
        String text = "İSTANBUL"; // String.toLowerCase() would make this one char longer
        assertEquals(text.length(), new Document("t", text).getLowerText().length());
    }

    @Test
    void queryIsTrimmedButKeepsInnerSpaces() {
        Query query = new Query("  Computer  Algorithm ");
        assertEquals("Computer  Algorithm", query.getPhrase());
        assertEquals("computer  algorithm", query.getLowerPhrase());
        assertThrows(IllegalArgumentException.class, () -> new Query(" "));
    }
}
