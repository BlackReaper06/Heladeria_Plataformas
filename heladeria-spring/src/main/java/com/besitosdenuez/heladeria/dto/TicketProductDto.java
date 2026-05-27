package com.besitosdenuez.heladeria.dto;

import java.math.BigDecimal;

public record TicketProductDto(
        Integer quantity,
        String name,
        BigDecimal price,
        BigDecimal subtotal,
        String comments
) {
}
