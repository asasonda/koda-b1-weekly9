package com.koda.kodaweekly9.models;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record Ticket(
    @Positive(message = "Ticket ID harus positive value")
    @NotNull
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
) {}
