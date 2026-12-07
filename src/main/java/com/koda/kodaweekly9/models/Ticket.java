package com.koda.kodaweekly9.models;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.Positive;

public record Ticket(
    @Positive(message = "Ticket ID harus positive value")
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id,

    @Column(nullable = false, unique = true)
    String reportNumber,

    @Column(nullable = false)
    String title,

    @Column(nullable = false)
    String description,

    @Column(nullable = false)
    String reporter,

    @Column(nullable = false)
    String category,

    @Column(nullable = false)
    TicketPriority priority,

    @Column(nullable = false)
    TicketStatus status,

    @Column(nullable = false, updatable = false)
    OffsetDateTime createdAt
) {}
