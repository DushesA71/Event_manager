package dev.sorokin.eventmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLocationRequestDTO(@NotBlank String name, @NotBlank String address, @NotNull int capacity, @NotNull String description) {
}
