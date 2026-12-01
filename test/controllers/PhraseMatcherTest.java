package controllers;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import models.Document;
import models.Query;
import org.junit.jupiter.api.Test;

class PhraseMatcherTest {

    private static final Query COMPUTER_ALGORITHM = new Query("computer algorithm");

    private static Document doc(String text) {
        return new Document("t", text);
    }

    /** S-2 and S-4: every example the spec says must match. */
    @Test
    void matchesEverySpecExample() {
        String[] matches = {
            "computer algorithm",
            "CoMpUtEr aLgOriThm",
            "The computer algorithm",
            "Computer Algorithms",
            "Randomized Computer Algorithms",
        };
        for (String text : matches) {
            assertTrue(PhraseMatcher.firstMatch(doc(text), COMPUTER_ALGORITHM) >= 0, text);
        }
    }

    /** S-3 and S-5: every example the spec says must not match. */
    @Test
    void rejectsEverySpecNonExample() {
        String[] nonMatches = {
            "Computer_Algorithm",
            "Computer  Algorithm",
            "Computing algorithms",
            "computer randomized algorithms",
        };
        for (String text : nonMatches) {
            assertEquals(-1, PhraseMatcher.firstMatch(doc(text), COMPUTER_ALGORITHM), text);
        }
    }

    @Test
    void firstMatchIsTheEarliest() {
        Document d = doc("x Computer Algorithm y computer algorithm");
        assertEquals(2, PhraseMatcher.firstMatch(d, COMPUTER_ALGORITHM));
    }

    /** Matches are counted left to right without overlapping, so "x of n" stays stable. */
    @Test
    void findAllIsAscendingAndNonOverlapping() {
        assertArrayEquals(new int[] {0, 2}, PhraseMatcher.findAll(doc("aaaa"), new Query("aa")));
        Document d = doc("CoMpUtEr aLgOrItHm and computer algorithm");
        assertArrayEquals(new int[] {0, 23}, PhraseMatcher.findAll(d, COMPUTER_ALGORITHM));
    }

    @Test
    void noMatchGivesMinusOneAndEmptyArray() {
        assertEquals(-1, PhraseMatcher.firstMatch(doc("nothing here"), COMPUTER_ALGORITHM));
        assertArrayEquals(new int[0], PhraseMatcher.findAll(doc("nothing here"), COMPUTER_ALGORITHM));
        assertEquals(-1, PhraseMatcher.firstMatch(doc("computer"), COMPUTER_ALGORITHM));
        assertArrayEquals(new int[0], PhraseMatcher.findAll(doc(""), COMPUTER_ALGORITHM));
    }

    /** The query is plain text, not a regular expression. */
    @Test
    void specialCharactersMatchLiterally() {
        assertEquals(4, PhraseMatcher.firstMatch(doc("use C++ (fast) now"), new Query("c++ (fast)")));
        assertEquals(-1, PhraseMatcher.firstMatch(doc("abc"), new Query("a.c")));
    }

    /** S-3: the space in the middle must be a real space. */
    @Test
    void lineBreakIsNotASpace() {
        assertEquals(-1, PhraseMatcher.firstMatch(doc("computer\nalgorithm"), COMPUTER_ALGORITHM));
    }
}
