package com.besitosdenuez.heladeria.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SaleRequest(
        @NotNull Long employeeId,
        @NotBlank String customerName,
        @NotBlank String paymentMethod,
        BigDecimal received,
        String cardLast4,
        String comments,
        @NotEmpty @Valid List<SaleItemRequest> items
) {
}
