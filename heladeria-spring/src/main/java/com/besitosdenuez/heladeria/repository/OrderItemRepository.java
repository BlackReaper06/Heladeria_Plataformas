package com.besitosdenuez.heladeria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.besitosdenuez.heladeria.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByTicketIdOrderByOrderItemIdAsc(Long ticketId);

    @Transactional
    void deleteByTicketId(Long ticketId);
}
