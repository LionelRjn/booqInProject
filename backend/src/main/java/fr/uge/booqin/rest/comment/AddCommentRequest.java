package fr.uge.booqin.rest.comment;

import jakarta.validation.constraints.NotBlank;

public record AddCommentRequest(@NotBlank String content, Long parentCommentId){}