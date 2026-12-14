package com.yuktha.incidentservice;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    // each filter is optional: a null value means "don't filter on this"
    @Query("SELECT t FROM Ticket t WHERE "
         + "(:status IS NULL OR t.status = :status) AND "
         + "(:severity IS NULL OR t.severity = :severity) AND "
         + "(:clientId IS NULL OR t.clientId = :clientId) AND "
         + "(:productAreaId IS NULL OR t.productAreaId = :productAreaId) AND "
         + "(:teamId IS NULL OR t.currentTeamId = :teamId) AND "
         + "(:createdBy IS NULL OR t.createdBy = :createdBy)")
    List<Ticket> search(@Param("status") String status,
                        @Param("severity") Integer severity,
                        @Param("clientId") Integer clientId,
                        @Param("productAreaId") Integer productAreaId,
                        @Param("teamId") Integer teamId,
                        @Param("createdBy") Integer createdBy,
                        Pageable pageable);

    // used by the dashboard
    @Query("SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status")
    List<Object[]> countByStatus();

    long countByStatusAndRcaShared(String status, Boolean rcaShared);

    long countBySeverityAndStatusNotInAndCreatedAtBefore(
            Integer severity, Collection<String> statuses, LocalDateTime before);
}