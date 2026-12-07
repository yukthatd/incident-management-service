package com.yuktha.incidentservice;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentRepository commentRepo;
    private final TicketRepository ticketRepo;
    private final UserRepository userRepo;

    public CommentController(CommentRepository commentRepo,
                             TicketRepository ticketRepo,
                             UserRepository userRepo) {
        this.commentRepo = commentRepo;
        this.ticketRepo = ticketRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<Comment> getComments(@PathVariable Integer ticketId) {
        if (!ticketRepo.existsById(ticketId)) {
            throw new TicketNotFoundException(ticketId);
        }
        return commentRepo.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    @PostMapping
    public Comment addComment(@PathVariable Integer ticketId,
                              @Valid @RequestBody Comment comment) {
        if (!ticketRepo.existsById(ticketId)) {
            throw new TicketNotFoundException(ticketId);
        }
        if (!userRepo.existsById(comment.getUserId())) {
            throw new IllegalArgumentException("User not found with id " + comment.getUserId());
        }
        comment.setTicketId(ticketId);
        comment.setCreatedAt(LocalDateTime.now());
        return commentRepo.save(comment);
    }
}