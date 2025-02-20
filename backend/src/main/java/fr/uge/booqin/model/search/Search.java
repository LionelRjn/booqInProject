package fr.uge.booqin.model.search;

import jakarta.validation.constraints.NotBlank;

public record Search(@NotBlank(message = "{search.content.notblank}") String content, SearchCriteria criteria) {
}
