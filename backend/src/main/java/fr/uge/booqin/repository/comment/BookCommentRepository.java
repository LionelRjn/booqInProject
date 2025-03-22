package fr.uge.booqin.repository.comment;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookCommentRepository extends CrudRepository<BookComment, Long> {

    @Query("SELECT bc FROM BookComment bc LEFT JOIN FETCH bc.user LEFT JOIN FETCH bc.replies WHERE bc.book.id = :bookId AND bc.parentComment IS NULL")
    List<BookComment> findByBookIdAndParentCommentIsNull(Long bookId);
    List<BookComment> findByBookIdAndParentCommentIsNullOrderByCreatedAtDesc(Long bookId);

    @Query("SELECT bc FROM BookComment bc LEFT JOIN FETCH bc.user LEFT JOIN FETCH bc.replies LEFT JOIN FETCH bc.book WHERE bc.parentComment.id = :parentCommentId")
    List<BookComment> findByParentCommentId(Long parentCommentId);

    List<BookComment> findByBook(Book book);

    Optional<BookComment> findById(Long id);
}