package com.yuktha.incidentservice;

import java.util.List;


import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;


import jakarta.validation.Valid;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @GetMapping
    public List<TicketResponse> getAll(@RequestParam(required = false) String status,
                                       @RequestParam(required = false) Integer severity,
                                       @RequestParam(required = false) Integer clientId,
                                       @RequestParam(required = false) Integer productAreaId,
                                       @RequestParam(required = false) Integer teamId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size,
                                       @AuthenticationPrincipal AuthUser user) {
        return service.search(status, severity, clientId, productAreaId, teamId, page, size, user);
    }

    @GetMapping("/{id}")
    public TicketResponse getOne(@PathVariable Integer id, @AuthenticationPrincipal AuthUser user) {
        return service.getById(id, user);
    }

    @PostMapping
    public TicketResponse create(@Valid @RequestBody CreateTicketRequest request,
                                 @AuthenticationPrincipal AuthUser user) {
        return service.create(request, user);
    }

    @PutMapping("/{id}/status")
    public TicketResponse updateStatus(@PathVariable Integer id, @RequestParam String status) {
        return service.updateStatus(id, status);
    }
    
    @PutMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Integer id, @RequestParam Integer userId) {
        return service.assign(id, userId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }}
