package views;

import javax.swing.JPanel;
import models.Query;

/** Placeholder (P5 replaces it): progress, Cancel, result drop-down and viewer for one search. */
public class SearchTab extends JPanel {

    private final Query query;

    public SearchTab(Query query) {
        this.query = query;
    }

    public Query getQuery() {
        return query;
    }
}
