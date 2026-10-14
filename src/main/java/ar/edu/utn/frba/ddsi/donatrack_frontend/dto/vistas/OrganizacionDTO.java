package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas;

public record OrganizacionDTO(
        String nombre,
        String ubicacion,
        String contacto,
        String iconoContacto,
        int necesidadesPendientes
) {}
