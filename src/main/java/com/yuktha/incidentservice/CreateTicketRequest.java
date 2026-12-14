package com.yuktha.incidentservice;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTicketRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Description is required") String description,
        @NotNull(message = "Severity is required")
        @Min(value = 1, message = "Severity must be between 1 and 4")
        @Max(value = 4, message = "Severity must be between 1 and 4") Integer severity,
        String type,
        Integer clientId,
        Integer productAreaId,
        Integer currentTeamId) {
}