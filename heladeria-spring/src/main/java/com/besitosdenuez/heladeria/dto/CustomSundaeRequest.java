package com.besitosdenuez.heladeria.dto;

public record CustomSundaeRequest(
        String syrup,
        Integer whippedCream,
        String mixeable,
        String sauceTopping,
        String placeableTopping,
        String pourableTopping
) {
}
