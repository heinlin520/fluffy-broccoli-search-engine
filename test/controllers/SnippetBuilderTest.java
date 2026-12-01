package controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SnippetBuilderTest {

    /** S-7: up to 40 characters before and up to 40 after the match. */
    @Test
    void fortyCharactersEachSide() {
        String text = "x".repeat(100) + "MATCH" + "y".repeat(100);
        assertEquals("x".repeat(40) + "MATCH" + "y".repeat(40), SnippetBuilder.build(text, 100, 5));
    }

    @Test
    void matchAtStartHasNoTextBefore() {
        String text = "MATCH" + "y".repeat(100);
        assertEquals("MATCH" + "y".repeat(40), SnippetBuilder.build(text, 0, 5));
    }

    @Test
    void matchAtEndHasNoTextAfter() {
        String text = "x".repeat(100) + "MATCH";
        assertEquals("x".repeat(40) + "MATCH", SnippetBuilder.build(text, 100, 5));
    }

    @Test
    void shortDocumentIsReturnedWhole() {
        assertEquals("ab MATCH cd", SnippetBuilder.build("ab MATCH cd", 3, 5));
    }

    /** The snippet is shown on one line in the drop-down, so line breaks and tabs become spaces. */
    @Test
    void lineBreaksAndTabsBecomeSpaces() {
        assertEquals("line one  MATCH here", SnippetBuilder.build("line one\r\nMATCH\there", 10, 5));
    }
}
