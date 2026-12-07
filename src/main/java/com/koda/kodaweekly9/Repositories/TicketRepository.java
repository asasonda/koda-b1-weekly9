package com.koda.kodaweekly9.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.koda.kodaweekly9.models.Ticket;

@Repository
public interface TicketRepository {
    List<Ticket> getAll();
    Optional<Ticket> findById(long id);
    // boolean createTicket(Ticket ticket);
    // Optional<Ticket> update(long id);
    // boolean deleteById(long id);
    List<Ticket> findAfter(long afterId, int limit);

}
