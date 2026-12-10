package com.koda.kodaweekly9.Services;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodaweekly9.Dto.TicketRequest;
import com.koda.kodaweekly9.Dto.TicketResponse;
import com.koda.kodaweekly9.Dto.UpdateTicketRequest;
import com.koda.kodaweekly9.Exception.InvalidRequestException;
import com.koda.kodaweekly9.Repositories.TicketRepository;
import com.koda.kodaweekly9.config.TicketProperties;
import com.koda.kodaweekly9.models.Ticket;
import com.koda.kodaweekly9.models.TicketPage;
import com.koda.kodaweekly9.models.TicketStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;
    private final TicketProperties properties;

    public List<Ticket> getAll() {
        return repository.getAll();
    }

    public Optional<Ticket> findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Invaid ID" + id);
        }
        return repository.findById(id);
    }

    public TicketPage findPage(long afterId, int size) {
        if (afterId < 0) {
            throw new InvalidRequestException("ID tidak boleh negative");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidRequestException("Page harus antara 1-100");
        }

        List<Ticket> results = repository.findAfter(afterId, size + 1);
        boolean hasMore = results.size() > size;
        List<Ticket> items = hasMore ? results.subList(0, size) : results;
        Long nextCursor = hasMore ? items.getLast().id() : null;

        return new TicketPage(items, nextCursor);
    }

    public TicketResponse createTicket(TicketRequest request) {
        var ticket = new Ticket(
                0L,
                request.reportNumber(),
                request.title(),
                request.description(),
                request.reporter(),
                request.category(),
                request.priority(),
                TicketStatus.OPEN,
                OffsetDateTime.now());

        var create = repository.createTicket(ticket);
        return TicketResponse.from(create);
    }

    public Optional<Ticket> update(long id, UpdateTicketRequest request) {
        if (id <= 0) {
            throw new InvalidRequestException("Ticket ID <= 0");
        }

        Optional<Ticket> existing = repository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Ticket replacement = new Ticket(
                id,
                request.reportNumber(),
                request.title(),
                request.description(),
                request.reporter(),
                request.category(),
                request.priority(),
                request.status(),
                existing.get().createdAt());

        return repository.update(replacement);
    }

    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Ticket ID <= 0");
        }
        return repository.deleteById(id);
    }
}
