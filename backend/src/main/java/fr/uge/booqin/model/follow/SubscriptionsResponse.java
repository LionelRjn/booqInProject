package fr.uge.booqin.model.follow;

import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;

import java.util.List;

public record SubscriptionsResponse(
        UserDetailsDTO user ,
        List<FollowUserDetailsDTO> followedUsers ,
    List<BookDetailsDTO> followedBooks,
        List<CollectionDTO> followedCollections
){}