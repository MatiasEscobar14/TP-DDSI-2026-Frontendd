package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica;

import java.time.LocalDateTime;
import java.util.List;

// Recepción confirmada de una donación, tal como la publica logística
public record RecepcionDTO(
        Long idDonacion,
        LocalDateTime fechaEntrega,
        List<String> fotos) {}
