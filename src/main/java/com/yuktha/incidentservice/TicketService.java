package com.yuktha.incidentservice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private static final Set<String> VALID_STATUSES =
            Set.of("OPEN", "IN_PROGRESS", "IN_DISCUSSION", "RESOLVED", "CLOSED", "REOPENED");

    private final TicketRepository repo;
    private final UserRepository userRepo;

    public TicketService(TicketRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public TicketResponse getById(Integer id, AuthUser user) {
        Ticket ticket = repo.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        // a client can only open their own tickets; for others it looks like it doesn't exist
        if (isClient(user) && !user.id().equals(ticket.getCreatedBy())) {
            throw new TicketNotFoundException(id);
        }
        return TicketResponse.from(ticket);
    }

    public List<TicketResponse> search(String status, Integer severity, Integer clientId,
                                       Integer productAreaId, Integer teamId,
                                       int page, int size, AuthUser user) {
        Integer createdBy = isClient(user) ? user.id() : null;
        return repo.search(status, severity, clientId, productAreaId, teamId, createdBy,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .stream()
                .map(TicketResponse::from)
                .toList();
    }

    public TicketResponse create(CreateTicketRequest req, AuthUser user) {
        Ticket ticket = new Ticket();
        ticket.setTitle(req.title());
        ticket.setDescription(req.description());
        ticket.setSeverity(req.severity());
        ticket.setCreatedBy(user.id());
        ticket.setType(req.type());
        ticket.setClientId(req.clientId());
        ticket.setProductAreaId(req.productAreaId());
        ticket.setCurrentTeamId(req.currentTeamId());
        ticket.setStatus("OPEN");
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        return TicketResponse.from(repo.save(ticket));
    }

    public TicketResponse updateStatus(Integer id, String status) {
        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Status must be one of " + VALID_STATUSES);
        }
        Ticket ticket = repo.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        ticket.setStatus(status);
        ticket.setUpdatedAt(LocalDateTime.now());
        if (status.equals("RESOLVED")) {
            ticket.setResolvedAt(LocalDateTime.now());
        } else if (status.equals("REOPENED")) {
            ticket.setResolvedAt(null);
        }
        return TicketResponse.from(repo.save(ticket));
    }

    public void delete(Integer id) {
        if (!repo.existsById(id)) {
            throw new TicketNotFoundException(id);
        }
        repo.deleteById(id);
    }
    public TicketResponse assign(Integer id, Integer userId) {
        Ticket ticket = repo.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
        User assignee = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id " + userId));
        if (!"EMPLOYEE".equals(assignee.getRole())) {
            throw new IllegalArgumentException("Tickets can only be assigned to employees");
        }
        ticket.setAssignedTo(userId);
        ticket.setUpdatedAt(LocalDateTime.now());
        return TicketResponse.from(repo.save(ticket));
    }

    private boolean isClient(AuthUser user) {
        return "CLIENT".equals(user.role());
    }
}