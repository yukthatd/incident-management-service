package com.yuktha.incidentservice;

import java.util.List;
import java.util.Set;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private static final Set<String> VALID_STATUSES =
            Set.of("OPEN", "IN_PROGRESS", "IN_DISCUSSION","RESOLVED", "CLOSED", "REOPENED");

    private final TicketRepository repo;

    public TicketController(TicketRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Ticket> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Ticket getOne(@PathVariable Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    @PostMapping
    public Ticket create(@Valid @RequestBody Ticket ticket) {
        ticket.setStatus("OPEN");
        ticket.setCreatedAt(java.time.LocalDateTime.now());
        ticket.setUpdatedAt(java.time.LocalDateTime.now());
        return repo.save(ticket);
    }

    @PutMapping("/{id}/status")
    public Ticket updateStatus(@PathVariable Integer id, @RequestParam String status) {
        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Status must be one of " + VALID_STATUSES);
        }
        Ticket ticket = repo.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        ticket.setStatus(status);
        ticket.setUpdatedAt(java.time.LocalDateTime.now());
        if (status.equals("RESOLVED")) {
            ticket.setResolvedAt(java.time.LocalDateTime.now());
        }
        return repo.save(ticket);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            throw new TicketNotFoundException(id);
        }
        repo.deleteById(id);
    }
}