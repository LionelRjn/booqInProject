package fr.uge.booqin.rest.collection;

import fr.uge.booqin.controller.collection.CollectionController;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.collection.CollectionDetailsResponseDTO;
import fr.uge.booqin.model.collection.CollectionsForBookResponseDTO;
import fr.uge.booqin.model.collection.MyCollectionsResponseDTO;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.comment.BookCollectionCommentService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.vote.BookCollectionCommentVoteService;
import fr.uge.booqin.service.vote.BookCollectionVoteService;
import fr.uge.booqin.service.vote.BookVoteService;
import fr.uge.booqin.utils.RoleUtils;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1")
public class CollectionRestController {

    private final UserService userService;
    private final CollectionService collectionService;
    private final BookVoteService bookVoteService;
    private final UserFollowService userFollowService;
    private final AuthorService authorService;
    private final CollectionFollowService collectionFollowService;
    private final BookCollectionVoteService bookCollectionVoteService;
    private final BookCollectionCommentService bookCollectionCommentService;
    private final BookCollectionCommentVoteService bookCollectionCommentVoteService;

    @GetMapping("/my-collections")
    public ResponseEntity<MyCollectionsResponseDTO> myCollections(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var username = principal.getName();
        var user = userService.findByUsernameFetchCollections(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with username : " + username + " not found"));
        var userFollowedCollection = userFollowService.findAllFollowedUsersCollections(user);
        return ResponseEntity.ok(new MyCollectionsResponseDTO(userFollowedCollection, user.getCollections(), user.getLikedCollection()
        ));
    }

    @PostMapping("/create-empty-collection")
    public ResponseEntity<Void> createEmptyCollectionProcess(@Valid @RequestBody BookCollection newCollection, Principal principal) {
        var username = principal.getName();
        try {
            userService.addCollectionToUser(username, newCollection);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/edit-collection/{id}")
    public ResponseEntity<BookCollection> editCollection(@PathVariable("id") Long id, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var collection = collectionService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
        CollectionController.checkOwnership(collection, principal.getName());
        return ResponseEntity.ok(collection);
    }

    @PostMapping("/edit-collection")
    public ResponseEntity<Void> editCollectionProcess(@Valid @RequestBody BookCollection editCollection) {
        try {
            collectionService.updateAfterEdit(editCollection);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete-collection/{id}")
    public ResponseEntity<Map<String, String>> deleteCollection(@PathVariable("id") Long id, Principal principal) {
        var collection = collectionService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));

        var isCollectionDeletable = collectionService.isCollectionDeletable(principal, collection);
        if (!isCollectionDeletable) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "tu ne peux pas supprimer cette collection");
        }

        if (!collectionService.removeCollection(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "collection not found");
        }

        var isAdmin = RoleUtils.isAdmin(principal);
        var isOwner = CollectionService.isOwnerOfCollection(principal, collection);

        var redirectUrl = (isAdmin && !isOwner) ? "/home" : "/my-collections";

        var response = new HashMap<String, String>();
        response.put("redirectUrl", redirectUrl);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/get-my-collections/{bookId}")
    public ResponseEntity<CollectionsForBookResponseDTO> getMyCollections(@PathVariable long bookId, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var username = principal.getName();
        var collections = collectionService.findAllByUserUsernameFetchBooks(username);
        return ResponseEntity.ok(new CollectionsForBookResponseDTO(collections));
    }

    @PostMapping("/add-book-to-collection/{collectionId}/{bookId}")
    public ResponseEntity<Void> addBookToCollectionProcess(@PathVariable("collectionId") long collectionId, @PathVariable("bookId") long bookId) {
        try {
            collectionService.addBookToCollection(collectionId, bookId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/delete-book-from-collection/{collectionId}/{bookId}")
    public ResponseEntity<Void> deleteBookFromCollectionProcess(@PathVariable("collectionId") Long collectionId, @PathVariable("bookId") Long bookId, Principal principal) {
        try {
            collectionService.removeBookFromCollection(collectionId, bookId);
            bookVoteService.removeUpVoteIfBookRemovedFromLikedCollection(principal.getName(), collectionId, bookId);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/collection/{id}")
    public ResponseEntity<CollectionDetailsResponseDTO> getCollection(@PathVariable long id, Principal principal) {
        var collection = collectionService.findByIdFetchBooksAndUser(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
        var isAdmin = RoleUtils.isAdmin(principal);
        var isOwner = CollectionService.isOwnerOfCollection(principal, collection);
        var isAdminOrOwner = isAdmin || isOwner;
        var isPrivate = !collection.isVisible();
        if (!isAdminOrOwner && isPrivate) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "collection.private.forbidden");
        }

        var comments = bookCollectionCommentService.getCommentsForCollection(id);

        if (principal != null) {
            var user = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            boolean isFollowing = collectionFollowService.isFollowing(user, collection);
            var buttonValue = isFollowing ? "Se désabonner" : "S'abonner";
            var noButton = isOwner || isPrivate;
            buttonValue = noButton ? "No Button" : buttonValue;

            return ResponseEntity.ok(new CollectionDetailsResponseDTO(
                    collection,
                    isAdminOrOwner,
                    isAdmin,
                    collectionService.isCollectionDeletable(principal, collection),
                    comments,
                    isFollowing,
                    buttonValue,
                    bookCollectionVoteService.getUserVote(principal.getName(), collection.getId()).orElse(null),
                    bookCollectionCommentVoteService.getUserVotesForComments(principal.getName(), comments)
            ));
        }

        return ResponseEntity.ok(new CollectionDetailsResponseDTO(
                collection,
                isAdminOrOwner,
                isAdmin,
                collectionService.isCollectionDeletable(principal, collection),
                comments,
                false,
                "S'abonner",
                null,
                null
        ));
    }

    @PostMapping("/create-new-collection-and-add-a-book-to-it/{bookId}")
    public ResponseEntity<Void> createCollectionAndAddABookProcess(@Valid @RequestBody BookCollection newCollection,
                                                                   @PathVariable("bookId") long bookId,
                                                                   Principal principal) {
        var username = principal.getName();
        try {
            collectionService.createCollectionAndAddABook(username, newCollection, bookId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-my-follow-collections/{id}")
    public ResponseEntity<CollectionDetailsResponseDTO> getFollowedCollection(@PathVariable long id) {
        var collection = userFollowService.findFollowedCollection(id);
        var comments = bookCollectionCommentService.getCommentsForCollection(id);

        return ResponseEntity.ok(new CollectionDetailsResponseDTO(
                collection,
                false,
                false,
                false,
                comments,
                false,
                "No Button",
                null,
                null
        ));
    }
}