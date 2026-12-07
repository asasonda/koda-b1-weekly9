package com.koda.kodaweekly9.controllers;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaweekly9.Dto.TicketPageResponse;
import com.koda.kodaweekly9.Dto.TicketResponse;
import com.koda.kodaweekly9.Services.TicketService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@Tag(name = "Ticket", description = "Ticket Management Api")
@RestController
@RequestMapping("/api/v1/ticket")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = Objects.requireNonNull(service);
    }

    @GetMapping("")
    public ResponseEntity<List<TicketResponse>> getAll() {
        List<TicketResponse> responses = service.getAll().stream().map(TicketResponse::from).toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> findById(@PathVariable("id") long id) {
        return ResponseEntity.of(service.findById(id).map(TicketResponse::from));
    }

    @GetMapping("/pagination")
    public ResponseEntity<TicketPageResponse> findPage(
        @RequestParam(name = "afterId", defaultValue = "0") @PositiveOrZero long afterId,
        @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        var page = service.findPage(afterId, size);
        var response = TicketPageResponse.from(page);
        return ResponseEntity.ok(response);
    }
    
    
    
}
