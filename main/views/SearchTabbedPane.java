package views;

import javax.swing.JTabbedPane;
import models.Query;

/** Placeholder (P5 replaces it): one tab per search, named after the search term. */
public class SearchTabbedPane extends JTabbedPane {

    public SearchTab openSearch(Query query) {
        SearchTab tab = new SearchTab(query);
        addTab(query.getPhrase(), tab);
        setSelectedComponent(tab);
        return tab;
    }
}
