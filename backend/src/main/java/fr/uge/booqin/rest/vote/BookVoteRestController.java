package fr.uge.booqin.rest.vote;

import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.model.vote.VoteResponseDTO;
import fr.uge.booqin.service.vote.BookVoteService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class BookVoteRestController {

    private final BookVoteService bookVoteService;

    @PostMapping("/books/vote-book/{bookId}")
    public ResponseEntity<VoteResponseDTO> voteForBook(
            @PathVariable Long bookId,
            @Valid @RequestBody VoteRequest voteRequest,
            @AuthenticationPrincipal User user) {
        
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            var voteResult = bookVoteService.vote(user.getUsername(), bookId, voteRequest.voteType());
            return ResponseEntity.ok(new VoteResponseDTO(voteResult.upVotes(), voteResult.downVotes(), voteResult.userVote()));
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}