package dev.sorokin.eventmanager.Error;

import jakarta.persistence.EntityNotFoundException;

public class LocationNotFoundException extends EntityNotFoundException {
    public LocationNotFoundException(String message) {
        super(message);
    }
}
