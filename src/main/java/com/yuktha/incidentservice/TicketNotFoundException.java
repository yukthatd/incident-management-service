package com.yuktha.incidentservice;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(Integer id) {
        super("Ticket not found with id " + id);
    }
}