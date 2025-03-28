package fr.uge.booqin.model.vote;

import fr.uge.booqin.hibernate.entity.vote.VoteType;
import jakarta.annotation.Nullable;

public record VoteResponseDTO(
    int newUpVotes,
    int newDownVotes,
    @Nullable VoteType currentUserVote
) {}