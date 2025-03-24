package fr.uge.booqin.controller.collection;

import fr.uge.booqin.hibernate.entity.book.Book;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.stream.Collectors;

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

    @GetMapping("/my-collections")
    public String myCollections(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var username = principal.getName();
//        var collections = collectionService.findAllByUserUsername(username);
//        model.addAttribute("collections", collections);
        var user = userService.findByUsernameFetchCollections(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with username : " + username + " not found"));
        var userFollowedCollection = userFollowService.findAllFollowedUsersCollections(user);
        model.addAttribute("userFollowedCollection", userFollowedCollection);
        model.addAttribute("collections", user.getCollections());
        model.addAttribute("likedCollection", user.getLikedCollection());
        return "collection/my-collections";
    }

    @GetMapping("/create-empty-collection")
    public String createEmptyCollection(Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("newCollection", new BookCollection());
        return "redirect:/my-collections";
    }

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

    public static void checkOwnership(BookCollection collection, String username) {
        if (!collection.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied! this collection does not belong to you!");
        }
    }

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

    @PostMapping("/add-book-to-collection/{collectionId}/{bookId}")
    public String addBookToCollectionProcess(@PathVariable("collectionId") long collectionId, @PathVariable("bookId") long bookId, Principal principal, Model model) {
        try{
            collectionService.addBookToCollection(collectionId, bookId);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/books/"+ bookId;
    }

    @PostMapping("/delete-book-from-collection/{collectionId}/{bookId}")
    public String deleteBookFromCollectionProcess(@PathVariable("collectionId") Long collectionId, @PathVariable("bookId") Long bookId, Principal principal, Model model, HttpServletRequest request) {
        try{
            collectionService.removeBookFromCollection(collectionId, bookId);
            bookVoteService.removeUpVoteIfBookRemovedFromLikedCollection(principal.getName(), collectionId, bookId);
        } catch (IllegalStateException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/collection/"+ collectionId;
//        var referer = request.getHeader("Referer"); // récup l'url de la page précédente
//        return "redirect:" + (referer != null ? referer : "/collection/" + collectionId);
    }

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

    @GetMapping("/create-new-collection-and-add-a-book-to-it/{bookId}")
    public String createCollectionAndAddABook(@PathVariable("bookId") long bookId, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("newCollection", new BookCollection());
        return "redirect:/books/" + bookId;
    }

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
