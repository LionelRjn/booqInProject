package fr.uge.booqin.model.book;

import java.util.List;

public record BorrowingsResponseDTO(List<BorrowingsDetailsDTO> borrowings) {
}
