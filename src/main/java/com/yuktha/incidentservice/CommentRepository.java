package com.yuktha.incidentservice;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Integer> {
    List<Comment> findByTicketIdOrderByCreatedAtAsc(Integer ticketId);
}