package com.koda.kodaweekly9.models;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TicketStatus {
    OPEN,
    IN,
    RESOLVE,
    CLOSE;

    @JsonCreator
    public static TicketStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return TicketStatus.valueOf(value.toUpperCase());
    }
}
