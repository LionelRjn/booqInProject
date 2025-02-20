package fr.uge.booqin.controller.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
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

@AllArgsConstructor
@Controller
public class CollectionController {

    private final UserService userService;
    private final CollectionService collectionService;

    @GetMapping("/my-collections")
    public String myCollections(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var username = principal.getName();
        var collections = collectionService.findAllByUserUsername(username);
        model.addAttribute("collections", collections);
        return "collection/my-collections";
    }

    @GetMapping("/create-empty-collection")
    public String createEmptyCollection(Model model) {
        model.addAttribute("collection", new BookCollection());
        return "collection/create-empty-collection";
    }

    @PostMapping("/create-empty-collection")
    public String createEmptyCollectionProcess(@Valid @ModelAttribute("collection") BookCollection collection, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "collection/create-empty-collection";
        }
        if (principal == null) {
            return "redirect:/login";
        }

        var username = principal.getName();
        try{
            userService.addCollectionToUser(username, collection);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        redirectAttributes.addFlashAttribute("successMessage", "Collection '" + collection.getTitle() + "' created successfully!");
        return "redirect:/my-collections";
    }

    public static void checkOwnership(BookCollection collection, String username) {
        if (!collection.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied! this collection does not belong to you!");
        }
    }

    @GetMapping("/edit-collection/{id}")
    public String editCollection(@PathVariable("id") Long id, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var collection = collectionService.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
        CollectionController.checkOwnership(collection, principal.getName());
        model.addAttribute("collection", collection);
        return "collection/edit-collection";
    }

    @PostMapping("/edit-collection")
    public String editCollectionProcess(@Valid @ModelAttribute("collection") BookCollection collection, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "collection/edit-collection";
        }
        try{
            collectionService.updateAfterEdit(collection);
        } catch (IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/my-collections";
    }

    @PostMapping("/delete-collection/{id}")
    public String deleteCollection(@PathVariable("id") Long id, Principal principal, RedirectAttributes redirectAttributes) {
        var collection = collectionService.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No collection with id : " + id));
        CollectionController.checkOwnership(collection, principal.getName());
        collectionService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Collection '" + collection.getTitle() + "' delete successfully!");
        return "redirect:/my-collections";
    }
}
