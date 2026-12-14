package com.yuktha.incidentservice;

import java.time.LocalDateTime;

public record CommentResponse(Integer id, Integer ticketId, Integer userId,
                              String text, LocalDateTime createdAt) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getTicketId(), c.getUserId(),
                c.getText(), c.getCreatedAt());
    }
}