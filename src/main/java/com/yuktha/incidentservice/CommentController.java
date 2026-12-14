package com.yuktha.incidentservice;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService service;

    public CommentController(CommentService service) {
        this.service = service;
    }

    @GetMapping
    public List<CommentResponse> getComments(@PathVariable Integer ticketId,
                                             @AuthenticationPrincipal AuthUser user) {
        return service.getComments(ticketId, user);
    }

    @PostMapping
    public CommentResponse addComment(@PathVariable Integer ticketId,
                                      @Valid @RequestBody CommentRequest request,
                                      @AuthenticationPrincipal AuthUser user) {
        return service.addComment(ticketId, request, user);
    }
}