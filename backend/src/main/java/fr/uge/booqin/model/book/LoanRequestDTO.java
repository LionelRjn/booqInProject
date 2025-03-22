package fr.uge.booqin.model.book;

import jakarta.validation.constraints.Min;

public record LoanRequestDTO(@Min(1) int quantity) {
    public static final LoanRequestDTO DEFAULT_QUANTITY = new LoanRequestDTO(1);
}