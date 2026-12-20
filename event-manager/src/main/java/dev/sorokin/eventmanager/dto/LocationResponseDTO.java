package dev.sorokin.eventmanager.dto;

import dev.sorokin.eventmanager.model.Location;

import java.io.Serializable;

/**
 * DTO for {@link Location}
 */
public record LocationResponseDTO(int id, String name, String address, Integer capacity,
                                  String description) implements Serializable {
}