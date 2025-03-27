package fr.uge.booqin.service.search;

import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchResult;

@FunctionalInterface
public interface SearchStrategy {

    SearchResult search(Search search);
}
