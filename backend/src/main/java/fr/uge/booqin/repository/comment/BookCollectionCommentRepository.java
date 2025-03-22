package fr.uge.booqin.repository.comment;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookCollectionCommentRepository extends CrudRepository<BookCollectionComment, Long> {

    @Query("SELECT bcc FROM BookCollectionComment bcc LEFT JOIN FETCH bcc.user LEFT JOIN FETCH bcc.replies WHERE bcc.collection.id = :collectionId AND bcc.parentComment IS NULL")
    List<BookCollectionComment> findByCollectionIdAndParentCommentIsNull(Long collectionId);

    @Query("SELECT bcc FROM BookCollectionComment bcc LEFT JOIN FETCH bcc.user LEFT JOIN FETCH bcc.replies LEFT JOIN FETCH bcc.collection WHERE bcc.parentComment.id = :parentCommentId")
    List<BookCollectionComment> findByParentCommentId(Long parentCommentId);

    Optional<BookCollectionComment> findById(Long id);
}
