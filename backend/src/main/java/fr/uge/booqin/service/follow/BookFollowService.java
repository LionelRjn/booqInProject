package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.BookFollowRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class BookFollowService {


    private BookFollowRepository bookFollowRepository;


    @Transactional
    public Set<Book> findFollows(User user) {
        return bookFollowRepository.findAllByUser(user)
                .stream()
                .map(BookFollow::getEntity)
                .collect(Collectors.toSet());
    }
}
