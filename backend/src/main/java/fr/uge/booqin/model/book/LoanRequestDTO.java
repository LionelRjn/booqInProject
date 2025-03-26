package fr.uge.booqin.model.book;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

public record LoanRequestDTO(
        @NotNull
        @Range(min = 1, max = 100, message = "{loanRequest.range}")
        Integer quantity) {
    public static final LoanRequestDTO DEFAULT_QUANTITY = new LoanRequestDTO(1);
}