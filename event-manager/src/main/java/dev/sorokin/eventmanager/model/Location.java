package dev.sorokin.eventmanager.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Location {
    private int id;
    private String name;
    private String address;
    private Integer capacity;
    private String description;
}