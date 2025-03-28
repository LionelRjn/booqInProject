package fr.uge.booqin.controller.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/// Controller managing book collections.
/// Allows users to create, edit, delete, and view their collections.
@AllArgsConstructor
@Controller
public class CollectionController {

    private final UserService userService;
    private final CollectionService collectionService;
    private final BookVoteService bookVoteService;
    private final UserFollowService userFollowService;
    private final AuthorService authorService;
    private final CollectionFollowService collectionFollowService;
    private final BookCollectionVoteService bookCollectionVoteService;
    private final BookCollectionCommentService bookCollectionCommentService;
    private final BookCollectionCommentVoteService bookCollectionCommentVoteService;


    /// Retrieves and displays the collections of the logged-in user.
    ///
    /// @param model Model for the view
    /// @param principal Logged-in user information
    /// @return The user's collections page
    /// @throws ResponseStatusException If the user is not found
    @GetMapping("/my-collections")
    public String myCollections(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var username = principal.getName();
        var user = userService.findByUsernameFetchCollections(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with username : " + username + " not found"));
        var userFollowedCollection = userFollowService.findAllFollowedUsersCollections(user);
        model.addAttribute("userFollowedCollection", userFollowedCollection);
        model.addAttribute("collections", user.getCollections());
        model.addAttribute("likedCollection", user.getLikedCollection());
        return "collection/my-collections";
    }


    /// Initializes the creation of an empty collection.
    ///
    /// @param model Model for the view
    /// @param principal Logged-in user information
    /// @param redirectAttributes Redirect attributes
    /// @return Redirect to the user's collections page
    @GetMapping("/create-empty-collection")
    public String createEmptyCollection(Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("newCollection", new BookCollection());
        return "redirect:/my-collections";
    }

    /// Handles the creation of an empty collection.
    ///
    /// @param newCollection New collection to be created
    /// @param bindingResult Validation results
    /// @param model Model for the view
    /// @param principal Logged-in user information
    /// @param redirectAttributes Redirect attributes
    /// @return Redirect to the collections page
    /// @throws ResponseStatusException If the user is not found
    @PostMapping("/create-empty-collection")
    public String createEmptyCollectionProcess(@Valid @ModelAttribute("newCollection") BookCollection newCollection, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("hasErrors", true);
            redirectAttributes.addFlashAttribute("newCollection", newCollection);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newCollection", bindingResult);
            return "redirect:/my-collections";
        }

        var username = principal.getName();
        try{
            userService.addCollectionToUser(username, newCollection);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        redirectAttributes.addFlashAttribute("successMessage", "Collection '" + newCollection.getTitle() + "' created successfully!");
        return "redirect:/my-collections";
    }

    /// Checks if the user is the owner of the collection.
    ///
    /// @param collection The collection to check
    /// @param username The username of the logged-in user
    /// @throws ResponseStatusException If the user is not the owner
    public static void checkOwnership(BookCollection collection, String username) {
        if (!collection.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied! this collection does not belong to you!");
        }
    }

    /// Initializes the editing of a collection.
    ///
    /// @param id ID of the collection
    /// @param model Model for the view
    /// @param principal Information about the currently logged-in user
    /// @param redirectAttributes Attributes for the redirection
    /// @return Redirection to the collections page
    /// @throws ResponseStatusException If the collection is not found
    @GetMapping("/edit-collection/{id}")
    public String editCollection(@PathVariable("id") Long id, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        var collection = collectionService.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
        CollectionController.checkOwnership(collection, principal.getName());
        redirectAttributes.addFlashAttribute("editCollection", collection);
        return "redirect:/my-collections";
    }


    /// Handles the submission of collection edits.
    ///
    /// @param editCollection The modified collection object with updated values
    /// @param bindingResult Contains validation results and potential errors
    /// @param model Spring MVC model for passing attributes to the view
    /// @param redirectAttributes Flash attributes for the redirect scenario
    /// @return String redirect path to the collections page
    /// @throws ResponseStatusException HTTP 404 if the collection cannot be found
    @PostMapping("/edit-collection")
    public String editCollectionProcess(@Valid @ModelAttribute("editCollection") BookCollection editCollection, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("hasErrors", true);
            redirectAttributes.addFlashAttribute("editCollection", editCollection);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.editCollection", bindingResult);
            return "redirect:/my-collections";
        }
        try{
            collectionService.updateAfterEdit(editCollection);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/my-collections";
    }

    /// Deletes a collection after verifying user permissions.
    ///
    /// Performs authorization checks to ensure the current user has rights to delete
    /// the specified collection. Admins can delete any collection.
    ///
    /// @param id The unique identifier of the collection to delete
    /// @param principal Authentication object containing current user details
    /// @param redirectAttributes Flash attributes for post-redirect display
    /// @return String redirect path:
    ///         - Collections page for successful owner deletions
    ///         - Homepage for admin deletions of others' collections
    /// @throws ResponseStatusException With appropriate HTTP status when:
    ///         - 404 if collection doesn't exist
    ///         - 403 if user lacks deletion rights
    @PostMapping("/delete-collection/{id}")
    public String deleteCollection(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirectAttributes) {
        var collection = collectionService.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
//        CollectionController.checkOwnership(collection, principal.getName());
        var isCollectionDeletable = collectionService.isCollectionDeletable(principal, collection);
        if (!isCollectionDeletable){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "tu ne peux pas supprimer cette collection");
        }
        if (!collectionService.removeCollection(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "collection not found"); //collection.get.notFound
        }
        redirectAttributes.addFlashAttribute("successMessage", "Collection '" + collection.getTitle() + "' delete successfully!");
        var isAdmin = RoleUtils.isAdmin(principal);
        var isOwner = CollectionService.isOwnerOfCollection(principal, collection);
        if (isAdmin && !isOwner){
            return "redirect:/home";
        }
        return "redirect:/my-collections";
    }


    /// Retrieves user's collections for book addition selection.
    ///
    /// Fetches all collections belonging to the authenticated user to present
    /// options for adding the specified book. Ensures proper authorization
    /// and prepares the selection interface.
    ///
    /// @param bookId The unique identifier of the book to be added to collections
    /// @param principal Authentication object containing current user credentials
    /// @param model View model for exposing collections data to the template
    /// @param redirectAttributes Flash attributes for status messages after redirect
    ///
    /// @return String redirect path to:
    ///         - Book details page after successful selection
    ///         - Previous view with error message if authorization fails
    ///
    /// @throws ResponseStatusException If:
    ///         - Book is not found (404)
    ///         - User lacks permission (403)
    @GetMapping("/get-my-collections/{bookId}")
    public String getMyCollections(@PathVariable long bookId, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        var username = principal.getName();
//        var collections = collectionService.findAllByUserUsername(username);
        var collections = collectionService.findAllByUserUsernameFetchBooks(username);
        redirectAttributes.addFlashAttribute("myCollectionsAdd", collections);
        return "redirect:/books/" + bookId;
    }


    /// Adds a book to the specified collection.
    ///
    /// @param collectionId Target collection identifier
    /// @param bookId Book identifier to add to collection
    /// @param principal Current authenticated user
    /// @param model View model container
    /// @return String redirect to book details page
    /// @throws ResponseStatusException HTTP 404 if collection/book not found
    @PostMapping("/add-book-to-collection/{collectionId}/{bookId}")
    public String addBookToCollectionProcess(@PathVariable("collectionId") long collectionId, @PathVariable("bookId") long bookId, Principal principal, Model model) {
        try{
            collectionService.addBookToCollection(collectionId, bookId);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/books/"+ bookId;
    }

    /// Removes a book from the specified collection.
    ///
    /// Also handles cleanup of related votes when removing from 'liked' collections.
    ///
    /// @param collectionId Source collection identifier
    /// @param bookId Book identifier to remove
    /// @param principal Current authenticated user
    /// @param model View model container
    /// @param request HTTP request object
    /// @return String redirect to collection details page
    /// @throws ResponseStatusException HTTP 404 if removal operation fails
    @PostMapping("/delete-book-from-collection/{collectionId}/{bookId}")
    public String deleteBookFromCollectionProcess(@PathVariable("collectionId") Long collectionId, @PathVariable("bookId") Long bookId, Principal principal, Model model, HttpServletRequest request) {
        try{
            collectionService.removeBookFromCollection(collectionId, bookId);
            bookVoteService.removeUpVoteIfBookRemovedFromLikedCollection(principal.getName(), collectionId, bookId);
        } catch (IllegalStateException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/collection/"+ collectionId;
    }

    /// Displays collection details with access control checks.
    ///
    /// Verifies visibility permissions and prepares complete collection view
    /// with comments, voting status, and follow information.
    ///
    /// @param id Collection identifier
    /// @param principal Current authenticated user
    /// @param model View model container
    /// @return String path to collection details template
    /// @throws ResponseStatusException HTTP 403 for private collections, 404 if not found
    @GetMapping("/collection/{id}")
    public String getCollection(@PathVariable long id, Principal principal, Model model) {
        var collection = collectionService.findByIdFetchBooksAndUser(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
        var isAdmin = RoleUtils.isAdmin(principal);
        var isOwner = CollectionService.isOwnerOfCollection(principal, collection);
        var isAdminOrOwner = isAdmin || isOwner;
        var isPrivate = !collection.isVisible();
        if (!isAdminOrOwner && isPrivate) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "collection.private.forbidden");
        }
        model.addAttribute("collection", collection);
        model.addAttribute("editable", isAdminOrOwner);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isCollectionDeletable", collectionService.isCollectionDeletable(principal, collection));

        var comments = bookCollectionCommentService.getCommentsForCollection(id);
        model.addAttribute("comments", comments);

        if (principal != null) {
            var user = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            boolean isFollowing = collectionFollowService.isFollowing(user, collection);
            model.addAttribute("isFollowing", isFollowing);
            var buttonValue = isFollowing ? "Se désabonner" : "S'abonner";
            var noButton = isOwner || isPrivate;
            buttonValue = noButton ? "No Button" : buttonValue;
            model.addAttribute("followText", buttonValue);

            // get the logged-in user's votes (collection + comments) (if authenticated)
            model.addAttribute("userVote", bookCollectionVoteService.getUserVote(principal.getName(), collection.getId()).orElse(null));
            model.addAttribute("userVoteMap", bookCollectionCommentVoteService.getUserVotesForComments(principal.getName(), comments));
            return "collection/collection-details";
        }
        model.addAttribute("isFollowing", false);
        model.addAttribute("followText","S'abonner");
        model.addAttribute("userVote", null);
        model.addAttribute("userVoteMap", null);
        return "collection/collection-details";
    }


    /// Prepares new collection creation flow for specific book.
    ///
    /// @param bookId Book identifier to associate with new collection
    /// @param model View model container
    /// @param principal Current authenticated user
    /// @param redirectAttributes Redirect flash attributes
    /// @return String redirect to book details page with new collection form
    @GetMapping("/create-new-collection-and-add-a-book-to-it/{bookId}")
    public String createCollectionAndAddABook(@PathVariable("bookId") long bookId, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("newCollection", new BookCollection());
        return "redirect:/books/" + bookId;
    }


    /// Processes new collection creation with book association.
    ///
    /// @param newCollection New collection data
    /// @param bindingResult Validation results
    /// @param bookId Book identifier to associate
    /// @param model View model container
    /// @param principal Current authenticated user
    /// @param request HTTP request object
    /// @param redirectAttributes Redirect flash attributes
    /// @return String redirect to book details page
    /// @throws ResponseStatusException HTTP 404 if operation fails
    @PostMapping("/create-new-collection-and-add-a-book-to-it/{bookId}")
    public String createCollectionAndAddABookProcess(@Valid @ModelAttribute("newCollection") BookCollection newCollection, BindingResult bindingResult, @PathVariable("bookId") long bookId, Model model, Principal principal, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("hasErrors", true);
            redirectAttributes.addFlashAttribute("newCollection", newCollection);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newCollection", bindingResult);
            return "redirect:/books/"+ bookId;
        }
        var username = principal.getName();
        try{
            collectionService.createCollectionAndAddABook(username, newCollection, bookId);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/books/"+ bookId;
    }


    /// Displays followed collection details in read-only mode.
    ///
    /// @param id Followed collection identifier
    /// @param principal Current authenticated user
    /// @param model View model container
    /// @param redirectAttributes Redirect flash attributes
    /// @return String path to collection details template (read-only view)
    @GetMapping("/get-my-follow-collections/{id}")
    public String getFollowedCollection(@PathVariable long id, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        var collection = userFollowService.findFollowedCollection(id);
        var isAdmin = false;
        var isAdminOrOwner = false;

        model.addAttribute("collection", collection);
        model.addAttribute("editable", isAdminOrOwner);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isCollectionDeletable", false);
        var comments = bookCollectionCommentService.getCommentsForCollection(id);
        model.addAttribute("comments", comments);
        model.addAttribute("isFollowing", false);
        model.addAttribute("followText", "No Button");
        model.addAttribute("userVote", null);
        model.addAttribute("userVoteMap", null);

        return "collection/collection-details";
    }
}
