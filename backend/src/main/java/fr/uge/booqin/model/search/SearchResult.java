package fr.uge.booqin.model.search;

import java.util.List;

public record SearchResult(List<BookSearchInfos> books, List<BookCollectionSearchInfos> collections, List<UserSearchInfos> users) {
}
