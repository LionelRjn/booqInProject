package fr.uge.booqin.controller.follow;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Controller
public class SubscriptionController {

    private final CollectionFollowService collectionFollowService;
    private final BookFollowService bookFollowService;
    private final UserFollowService userFollowService;
    private final UserService userService;

    @GetMapping("/my-subscriptions")
    public String mySubscriptions(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }


        // Récupérer l'utilisateur connecté
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));


        System.out.println("fiurhsdfffffffffffffffffffffffffffffffffffffffn   : " + user.getUsername());
        // Convertir l'utilisateur en DTO
        var userDetailsDTO = UserDetailsDTO.from(user);
        //System.out.println("ieufgcizuefgiuzegfizeugfiugezigfi "+user.getFollowingUsers().stream().map(::toString).collect(Collectors.joining(",")));
        // Récupérer les utilisateurs suivis et les convertir en DTOs
        var followedUsers = userFollowService.findFollows(user).stream()
                .map(UserDetailsDTO::from)
                .toList();


        // Récupérer les livres suivis et les convertir en DTOs
        var followedBooks = bookFollowService.findFollows(user).stream()
                .map(BookDetailsDTO::from) // Utilisation de la méthode `from` de BookDetailsDTO
                .collect(Collectors.toList());

        // Récupérer les collections suivies et les convertir en DTOs
        var followedCollections = collectionFollowService.findFollows(user).stream()
                .map(CollectionDTO::from) // Utilisation de la méthode `from` de CollectionDTO
                .collect(Collectors.toList());

        // Ajouter les données au modèle
        model.addAttribute("user", userDetailsDTO);
        model.addAttribute("followedUsers", followedUsers);
        model.addAttribute("followedBooks", followedBooks);
        model.addAttribute("followedCollections", followedCollections);

        return "follow/subscriptions";
    }
}