package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;

public interface UserCollectionNotification {

    /// <summary>
    /// Called when a user comments on a collection
    /// </summary>
    /// <param name="user">The user who commented on the collection</param>
    /// <param name="collection">The book collection that was commented on</param>
    void onComment(User user, BookCollection collection);

    /// <summary>
    /// Called when a user votes for a collection
    /// </summary>
    /// <param name="user">The user who voted for the collection</param>
    /// <param name="collection">The book collection that received a vote</param>
    void onVote(User user, BookCollection collection);
}