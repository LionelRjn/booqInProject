package fr.uge.booqin.controller.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Controller
public class CollectionController {

    private final CollectionRepository collectionRepository;
    private final UserRepository userRepository;

    @GetMapping("/create-empty-collection")
    public String createEmptyCollection(Model model) {
        model.addAttribute("collection", new BookCollection());
        return "collection/create-empty-collection";
    }

    @PostMapping("/create-empty-collection")
    public String createEmptyCollectionProcess(@Valid @ModelAttribute("collection") BookCollection collection, BindingResult bindingResult, Model model, Principal principal) {
        if (bindingResult.hasErrors()) {
            return "collection/create-empty-collection";
        }

        var username = principal.getName();
        var user = userRepository.findByIdFetchCollections(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        user.getCollections().add(collection);
        collection.setUser(user);
        collectionRepository.save(collection);
        return "redirect:/my-collections";
    }

//    @GetMapping("/my-collections")
//    public String myCollections(Model model) {
//        var test = List.of(new BookCollection("abcdef", false, "1er", Set.of()), new BookCollection("efsifjes", true, "2eme", Set.of()));
//        model.addAttribute("collections", test);
//        return "collection/my-collections";
//    }

    @GetMapping("/my-collections")
    public String myCollections(Model model, Principal principal) {
        var username = principal.getName(); // récupère l'username de l'utilisateur connecté
        var user = userRepository.findByIdFetchCollections(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        model.addAttribute("collections", user.getCollections());
        return "collection/my-collections";
    }
}
