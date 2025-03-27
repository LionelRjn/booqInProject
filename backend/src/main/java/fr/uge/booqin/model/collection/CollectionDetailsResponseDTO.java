package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.model.comment.CommentDTO;

import java.util.List;
import java.util.Map;

public record CollectionDetailsResponseDTO(
            Long id,
            String title,
            String description,
            boolean visible,
            int upVotes,
            int downVotes,
            UserDetailsInCollectionDTO owner,
            List<BookInCollectionDTO> books,
            boolean editable,
            boolean isAdmin,
            boolean isCollectionDeletable,
            List<CommentDTO> comments,
            boolean isFollowing,
            String followText,
            VoteType userVote,
            Map<Long, VoteType> userVoteMap
    ) {
        public static CollectionDetailsResponseDTO from(
                BookCollection collection,
                boolean editable,
                boolean isAdmin,
                boolean isCollectionDeletable,
                List<BookCollectionComment> comments,
                boolean isFollowing,
                String followText,
                VoteType userVote,
                Map<Long, VoteType> userVoteMap
        ) {
            return new CollectionDetailsResponseDTO(
                    collection.getId(),
                    collection.getTitle(),
                    collection.getDescription(),
                    collection.isVisible(),
                    collection.getUpVotes(),
                    collection.getDownVotes(),
                    collection.getUser() != null
                            ? new UserDetailsInCollectionDTO(collection.getUser().getId(), collection.getUser().getUsername())
                            : null,
                    collection.getBooks() != null
                            ? collection.getBooks().stream().map(BookInCollectionDTO::from).toList()
                            : List.of(),
                    editable,
                    isAdmin,
                    isCollectionDeletable,
                    comments != null
                            ? comments.stream().map(CommentDTO::from).toList()
                            : List.of(),
                    isFollowing,
                    followText,
                    userVote,
                    userVoteMap
            );
        }
    }