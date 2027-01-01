package com.koda.kodaweekly9.models;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record Ticket(
    @Positive(message = "Ticket ID harus positive value")
    long id,

    @NotBlank(message = "Report Number is Required")
    @Size(max = 100, message = "Max karakter report number 100")
    String reportNumber,

    @NotBlank
    String title,

    String description,

    @NotBlank
    String reporter,

    @NotBlank
    String category,

    @NotNull
    TicketPriority priority,

    @NotNull
    TicketStatus status,

    @NotNull
    OffsetDateTime createdAt
) {
    public Ticket(
        String reportNumber,
        String title,
        String description,
        String reporter,
        String category,
        TicketPriority priority
    ) {
        this(
            0L,
            reportNumber,
            title,
            description,
            reporter,
            category,
            priority,
            TicketStatus.OPEN,
            OffsetDateTime.now()
        );
    }

    // untuk update karna ga perlu update status
    public Ticket(
        Ticket current,
        String reportNumber,
        String title,
        String description,
        String reporter,
        String category,
        TicketPriority priority
    ) {
        this(
            current.id(),
            reportNumber,
            title,
            description,
            reporter,
            category,
            priority,
            current.status(),
            current.createdAt()
        );
    }
}
