package com.koda.kodaweekly9.Exception;

public class TicketRuleViolationException extends RuntimeException {
    public TicketRuleViolationException(String message){
        super(message);
    }
}
