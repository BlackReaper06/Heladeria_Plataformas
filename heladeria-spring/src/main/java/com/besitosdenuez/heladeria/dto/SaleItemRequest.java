package com.besitosdenuez.heladeria.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SaleItemRequest(
        @NotNull Long menuItemId,
        @Min(1) int quantity,
        String comments,
        CustomSundaeRequest customData
) {
}
