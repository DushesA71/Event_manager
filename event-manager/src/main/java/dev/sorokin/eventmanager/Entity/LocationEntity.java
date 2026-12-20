package dev.sorokin.eventmanager.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "locations", indexes = {
        @Index(name = "idx_locationentity_name_unq", columnList = "name", unique = true)
})
@Getter
@Setter
public class LocationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull
    int id;

    @NotBlank
    
	String name;

    @NotBlank
    String address;

    @NotNull
    int capacity;
    @NotNull
    String description;
}
