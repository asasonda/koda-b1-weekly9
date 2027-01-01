package com.koda.kodaweekly9.Services;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.koda.kodaweekly9.Dto.TicketRequest;
import com.koda.kodaweekly9.Dto.TicketResponse;
import com.koda.kodaweekly9.Dto.TicketSearchPageResponse;
import com.koda.kodaweekly9.Dto.UpdateTicketRequest;
import com.koda.kodaweekly9.Exception.DuplicateException;
import com.koda.kodaweekly9.Exception.InvalidRequestException;
import com.koda.kodaweekly9.Exception.NotFoundException;
import com.koda.kodaweekly9.Repositories.TicketRepository;
import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.config.TicketProperties;
import com.koda.kodaweekly9.models.Ticket;
import com.koda.kodaweekly9.models.TicketPage;
import com.koda.kodaweekly9.models.TicketPriority;
import com.koda.kodaweekly9.models.TicketStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository repository;
    private final TicketProperties properties;

    public Optional<Ticket> findByIdViaSelfInvocation(long id){
        return this.findById(id);
    }

    @TrackExecutionTime
    public List<Ticket> getAll() {
        return repository.getAll();
    }

    @TrackExecutionTime
    public Optional<Ticket> findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Invaid ID" + id);
        }
        
        return repository.findById(id)
            .or(() -> {
                throw new NotFoundException(id);
            });
    }

    @TrackExecutionTime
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

    @TrackExecutionTime
    public TicketResponse createTicket(TicketRequest request) {
        boolean duplicate = repository.getAll()
                .stream()
                .anyMatch(ticket -> ticket.reportNumber().equalsIgnoreCase(request.reportNumber()));

        if (duplicate) {
            throw new DuplicateException("ReportNumber already exists");
        }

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

    @TrackExecutionTime
    public Optional<Ticket> update(long id, UpdateTicketRequest request) {
        if (id <= 0) {
            throw new InvalidRequestException("Ticket ID harus lebih dari 0");
        }

        if (request == null) {
            throw new InvalidRequestException("Update request is required");
        }

        Optional<Ticket> existing = repository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Ticket current = existing.get();
        boolean duplicate = repository.getAll()
                .stream()
                .anyMatch(ticket ->
                        ticket.id() != id &&
                        ticket.reportNumber().equalsIgnoreCase(request.reportNumber()));

        if (duplicate) {
            throw new DuplicateException("Report number already exists");
        }

        Ticket replacement = new Ticket(
                current,
                request.reportNumber(),
                request.title(),
                request.description(),
                request.reporter(),
                request.category(),
                request.priority()
        );
        return repository.update(replacement);
    }

    @TrackExecutionTime
    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Ticket ID <= 0");
        }
        Optional<Ticket> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }

        return repository.deleteById(id);
    }

    public TicketSearchPageResponse searchTickets(
        String keyword,
        String category,
        TicketPriority priority,
        TicketStatus status,
        String sortBy,
        String direction,
        int page,
        int size
    ) {
        if (page < 0) {
            throw new InvalidRequestException("Page cannot be negative");
        }

        if (size < 1 || size > properties.maxPageSize()) {
            throw new InvalidRequestException("Invalid page size");
        }

        var stream = repository.getAll().stream();

        if (keyword != null && !keyword.isBlank()) {
            String search = keyword.trim().toLowerCase(Locale.ROOT);

            stream = stream.filter(ticket ->
                contains(ticket.reportNumber(), search) ||
                contains(ticket.title(), search) ||
                contains(ticket.description(), search) ||
                contains(ticket.reporter(), search)
            );
        }

        if (category != null && !category.isBlank()) {
            String categoryFilter = category.trim();

            stream = stream.filter(ticket ->
                ticket.category().equalsIgnoreCase(categoryFilter)
            );
        }

        if (priority != null) {
            stream = stream.filter(ticket ->
                ticket.priority() == priority
            );
        }

        if (status != null) {
            stream = stream.filter(ticket ->
                ticket.status() == status
            );
        }

        Comparator<Ticket> comparator = switch (sortBy.toLowerCase(Locale.ROOT)) {
            case "id" -> Comparator.comparingLong(Ticket::id);
            case "title" -> Comparator.comparing(
                Ticket::title,
                String.CASE_INSENSITIVE_ORDER
            );
            case "category" -> Comparator.comparing(
                Ticket::category,
                String.CASE_INSENSITIVE_ORDER
            );
            case "priority" -> Comparator.comparing(Ticket::priority);
            case "status" -> Comparator.comparing(Ticket::status);
            case "createdat" -> Comparator.comparing(Ticket::createdAt);
            default -> throw new InvalidRequestException("Invalid sort field");
        };

        if ("DESC".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        } else if (!"ASC".equalsIgnoreCase(direction)) {
            throw new InvalidRequestException("Invalid sort direction");
        }

        List<Ticket> filteredTickets = stream
            .sorted(comparator)
            .toList();

        long totalElements = filteredTickets.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        List<TicketResponse> items = filteredTickets.stream()
            .skip((long) page * size)
            .limit(size)
            .map(TicketResponse::from)
            .toList();

        return new TicketSearchPageResponse(
            items,
            totalElements,
            totalPages,
            page,
            size
        );
    }

    private boolean contains(String value, String keyword) {
        return value != null &&
            value.toLowerCase(Locale.ROOT).contains(keyword);
    }
    
}
