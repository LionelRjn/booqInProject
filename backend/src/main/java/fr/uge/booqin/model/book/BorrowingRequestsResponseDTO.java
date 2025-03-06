package fr.uge.booqin.model.book;

import java.util.List;

public record BorrowingRequestsResponseDTO(List<BorrowingRequestsDetailsDTO> borrowingRequests) {
}
