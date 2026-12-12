package com.koda.kodaweekly9.Dto;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.models.Ticket;
import com.koda.kodaweekly9.models.TicketPriority;
import com.koda.kodaweekly9.models.TicketStatus;

public record TicketResponse(
    long id,
    String reportNumber,
    String title,
    String description,
    String category,
    TicketPriority priority,
    TicketStatus status,
    OffsetDateTime createdAt
) {
    public static TicketResponse from(Ticket ticket){
        return new TicketResponse(
            ticket.id(), 
            ticket.reportNumber(), 
            ticket.title(),
            ticket.description(),
            ticket.category(),
            ticket.priority(),
            ticket.status(),
            ticket.createdAt()
        );
    }
}
