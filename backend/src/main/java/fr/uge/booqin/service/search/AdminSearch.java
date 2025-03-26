package fr.uge.booqin.service.search;

import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AdminSearch implements SearchStrategy {

    private final BookService bookService;
    private final CollectionService collectionService;
    private final UserService userService;

    @Override
    @Transactional
    public SearchResult search(Search search) {
        var books = bookService.search(search).stream().map(BookSearchDTO::from).toList();
        var collections = collectionService.searchIncludingPrivate(search).stream().map(BookCollectionSearchDTO::from).toList(); // TODO make it see private coll also
        var users = userService.search(search).stream().map(UserSearchDTO::from).toList();
        return new SearchResult(books, collections, users);
    }
}
