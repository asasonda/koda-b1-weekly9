package com.koda.kodaweekly9.models;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TicketPriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    @JsonCreator
    public static TicketPriority fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return TicketPriority.valueOf(value.toUpperCase());
    }
}
