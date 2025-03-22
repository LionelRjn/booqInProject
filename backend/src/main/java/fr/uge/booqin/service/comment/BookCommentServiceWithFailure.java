package fr.uge.booqin.service.comment;

import fr.uge.booqin.repository.comment.BookCommentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class BookCommentServiceWithFailure {
    private final BookCommentRepository bookCommentRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    @Transactional
    public boolean removeComment(long id) {
        var commentOpt = bookCommentRepository.findById(id);
        if (commentOpt.isEmpty()) {
            return false;
        }
        var comment = commentOpt.orElseThrow();
        // remove cascade => replies, votes

        em.remove(comment);
        return true;
    }
}
