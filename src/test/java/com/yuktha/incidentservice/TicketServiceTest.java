package com.yuktha.incidentservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TicketServiceTest {

    private TicketRepository repo;
    private TicketService service;

    private final AuthUser client = new AuthUser(2, "client@test.com", "CLIENT");
    private final AuthUser employee = new AuthUser(3, "employee@test.com", "EMPLOYEE");

    @BeforeEach
    void setUp() {
        repo = mock(TicketRepository.class);
        service = new TicketService(repo, mock(UserRepository.class));
    }

    private Ticket ticketOwnedBy(Integer ownerId) {
        Ticket t = new Ticket();
        t.setTitle("Login fails");
        t.setCreatedBy(ownerId);
        t.setStatus("OPEN");
        return t;
    }

    @Test
    void getById_employeeCanSeeAnyTicket() {
        when(repo.findById(5)).thenReturn(Optional.of(ticketOwnedBy(2)));

        TicketResponse response = service.getById(5, employee);

        assertEquals("Login fails", response.title());
    }

    @Test
    void getById_clientCannotSeeSomeoneElsesTicket() {
        when(repo.findById(5)).thenReturn(Optional.of(ticketOwnedBy(99)));

        assertThrows(TicketNotFoundException.class, () -> service.getById(5, client));
    }

    @Test
    void getById_missingTicketThrowsNotFound() {
        when(repo.findById(5)).thenReturn(Optional.empty());

        assertThrows(TicketNotFoundException.class, () -> service.getById(5, employee));
    }

    @Test
    void create_setsOpenStatusAndTakesCreatorFromToken() {
        when(repo.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));
        CreateTicketRequest req =
                new CreateTicketRequest("Login fails", "500 on login", 1, "INCIDENT", 1, 1, 1);

        TicketResponse response = service.create(req, client);

        assertEquals("OPEN", response.status());
        assertEquals(2, response.createdBy());
    }

    @Test
    void updateStatus_resolvedSetsResolvedAt() {
        when(repo.findById(1)).thenReturn(Optional.of(ticketOwnedBy(2)));
        when(repo.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse response = service.updateStatus(1, "RESOLVED");

        assertEquals("RESOLVED", response.status());
        assertNotNull(response.resolvedAt());
    }

    @Test
    void updateStatus_invalidStatusIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.updateStatus(1, "BANANA"));
    }
}