package dev.sorokin.eventmanager.Error;

import java.time.LocalDateTime;

public record ErrorMessageResponseDTO(String message , String detailedMessage, LocalDateTime dateTime){
};
