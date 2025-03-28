package fr.uge.booqin.service.vote;

import fr.uge.booqin.hibernate.entity.vote.VoteType;
import jakarta.annotation.Nullable;

public record VoteResult(
    int upVotes,
    int downVotes,
    @Nullable VoteType userVote
) {}