package com.foodpe.backend.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * DTO for the request body when a user (restaurant owner) wants to set
 * the specific maximum capacity for a future or present date.
 */
public class SetCapacityRequest {

    @NotNull(message = "Date is required.")
    @FutureOrPresent(message = "Capacity can only be set for today or a future date.")
    public LocalDate date;

    @NotNull(message = "Capacity value is required.")
    @PositiveOrZero(message = "Capacity must be zero or a positive number.")
    public Integer newCapacity;

    public LocalDate getDate() {
        return date;
    }

    public Integer getNewCapacity() {
        return newCapacity;
    }
}
