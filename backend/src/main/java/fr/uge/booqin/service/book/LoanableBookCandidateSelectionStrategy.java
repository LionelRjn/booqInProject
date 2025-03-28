package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;

import java.util.List;
import java.util.Optional;

@FunctionalInterface
public interface LoanableBookCandidateSelectionStrategy {
    Optional<LoanableBook> selection(List<LoanableBook> books);
}
