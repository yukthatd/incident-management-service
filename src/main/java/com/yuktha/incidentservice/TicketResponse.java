package com.yuktha.incidentservice;

import java.time.LocalDateTime;

public record TicketResponse(
        Integer id,
        String title,
        String description,
        Integer severity,
        String status,
        Integer createdBy,
        Integer assignedTo,
        LocalDateTime createdAt,
        String type,
        Integer clientId,
        Integer productAreaId,
        Integer currentTeamId,
        String fault,
        String rootCause,
        Boolean rcaShared,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt) {

    public static TicketResponse from(Ticket t) {
        return new TicketResponse(
                t.getId(), t.getTitle(), t.getDescription(), t.getSeverity(),
                t.getStatus(), t.getCreatedBy(), t.getAssignedTo(), t.getCreatedAt(),
                t.getType(), t.getClientId(), t.getProductAreaId(), t.getCurrentTeamId(),
                t.getFault(), t.getRootCause(), t.getRcaShared(),
                t.getUpdatedAt(), t.getResolvedAt());
    }
}