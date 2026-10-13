package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.error;

import java.time.Instant;

public record ErrorResponseDTO(
        String error,
        String message,
        Instant timestamp
) {}
