package fr.uge.booqin.model.search;

import java.util.List;

public record SearchResult(List<BookSearchDTO> books, List<BookCollectionSearchDTO> collections, List<UserSearchDTO> users) {
}
