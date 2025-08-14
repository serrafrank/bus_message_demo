package com.bus.demo.presentation.mappers;

import com.bus.demo.domain.valueobjects.Money;
import com.bus.demo.presentation.dto.MoneyDTO;

/**
 * Mapper utility for converting between MoneyDTO and domain Money objects.
 * This mapper ensures proper separation between presentation layer DTOs and domain objects.
 */
public final class MoneyMapper {

    private MoneyMapper() {
        // Utility class - prevent instantiation
    }

    /**
     * Converts a MoneyDTO to a domain Money object.
     *
     * @param moneyDTO the DTO to convert
     * @return the domain Money object
     */
    public static Money toDomain(MoneyDTO moneyDTO) {
        if (moneyDTO == null) {
            return null;
        }
        return Money.of(moneyDTO.amount(), moneyDTO.currency());
    }

    /**
     * Converts a domain Money object to a MoneyDTO.
     *
     * @param money the domain Money object to convert
     * @return the MoneyDTO
     */
    public static MoneyDTO toDTO(Money money) {
        if (money == null) {
            return null;
        }
        return new MoneyDTO(money.getNumberStripped(), money.currency());
    }
}