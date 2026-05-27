package com.besitosdenuez.heladeria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.besitosdenuez.heladeria.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findAllByOrderByTicketIdAsc();
}
