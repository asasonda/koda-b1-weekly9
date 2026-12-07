package com.koda.kodaweekly9.Repositories;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import com.koda.kodaweekly9.Exception.InvalidRequestException;
import com.koda.kodaweekly9.models.Ticket;
import com.koda.kodaweekly9.models.TicketPriority;
import com.koda.kodaweekly9.models.TicketStatus;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Repository 
public class InMemoryRepository implements TicketRepository {
    private final Logger log = LoggerFactory.getLogger(InMemoryRepository.class);
    
    private final ConcurrentNavigableMap<Long, Ticket> tickets = new ConcurrentSkipListMap<>(
        Map.of(
            1L, new Ticket(
                1, 
                "TKT-2026-0001", 
                "Aplikasi sering Error saat upload gambar", 
                "Pada saat upload gambar > 2mb, aplikasi sering close otomatis", "Budi Santoso", 
                "Bug", 
                TicketPriority.HIGH, 
                TicketStatus.OPEN,
                OffsetDateTime.of(2026,12,7, 22, 15,0,0, ZoneOffset.ofHours(7))
            )
        )
    );



    @PostConstruct
    void initialSeedData(){
        log.info("Ticketing di repository di initialization", tickets.size());
    }

    @PreDestroy
    public void shutDown(){
        log.info("Ticket di berhentikan");
    }


    @Override
    public List<Ticket> getAll() {
        return tickets.values().stream().toList();
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    // @Override
    // public boolean createTicket(Ticket ticket) {
    //     return 
    // }

    // @Override
    // public Optional<Ticket> update(long id) {
    //     throw new UnsupportedOperationException("Unimplemented method 'update'");
    // }

    // @Override
    // public boolean deleteById(long id) {
    //     throw new UnsupportedOperationException("Unimplemented method 'deleteById'");
    // }

    @Override
    public List<Ticket> findAfter(long afterId, int limit) {
        if(afterId < 0 || limit < 0 || limit > 100) throw new InvalidRequestException("Invalid pagination parameter");

        return tickets.tailMap(afterId, false)
                        .values()
                        .stream()
                        .limit(5)
                        .toList();
    }
    
}
