package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.vote.VoteType;

import java.util.List;
import java.util.Map;

public record CollectionDetailsResponseDTO(
            BookCollection collection,
            boolean editable,
            boolean isAdmin,
            boolean isCollectionDeletable,
            List<BookCollectionComment> comments,
            boolean isFollowing,
            String followText,
            VoteType userVote,
            Map<Long, VoteType> userVoteMap
) {}