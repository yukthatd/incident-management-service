package com.yuktha.incidentservice;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private final CommentRepository commentRepo;
    private final TicketService ticketService;

    public CommentService(CommentRepository commentRepo, TicketService ticketService) {
        this.commentRepo = commentRepo;
        this.ticketService = ticketService;
    }

    public List<CommentResponse> getComments(Integer ticketId, AuthUser user) {
        ticketService.getById(ticketId, user); // 404 if missing, or if a client doesn't own it
        return commentRepo.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(CommentResponse::from)
                .toList();
    }

    public CommentResponse addComment(Integer ticketId, CommentRequest req, AuthUser user) {
        ticketService.getById(ticketId, user); // same access rule, written once
        Comment comment = new Comment();
        comment.setTicketId(ticketId);
        comment.setUserId(user.id());
        comment.setText(req.text());
        comment.setCreatedAt(LocalDateTime.now());
        return CommentResponse.from(commentRepo.save(comment));
    }
}