package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@AllArgsConstructor
@Controller
public class UserFollowController {

    private UserFollowService userFollowService;
    private UserService userService;

    @PostMapping("/subscribe")
    public String subscribe(@RequestParam("followedId") Long followedId, Principal principal ) {
        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));;
        var followed = userService.findById(followedId).orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));


        if (userFollowService.isFollowing(user, followed)) {
            userFollowService.unsubscribe(user, followed);  // Désabonnement
        } else {
            userFollowService.subscribe(user, followed);  // Abonnement
        }



        return "redirect:/users/" + followedId;


    }
}
