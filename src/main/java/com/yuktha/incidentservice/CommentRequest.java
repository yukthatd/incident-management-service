package com.yuktha.incidentservice;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(
        @NotBlank(message = "Comment text is required") String text) {
}