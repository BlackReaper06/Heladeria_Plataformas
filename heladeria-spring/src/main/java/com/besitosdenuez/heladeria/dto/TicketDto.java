package com.besitosdenuez.heladeria.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record TicketDto(
        Long ticketId,
        LocalDateTime fecha,
        String empleado,
        String cliente,
        String storeName,
        String metodo,
        BigDecimal total,
        BigDecimal received,
        BigDecimal change,
        String card,
        List<TicketProductDto> productos
) {
}
