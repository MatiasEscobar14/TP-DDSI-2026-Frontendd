package ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro;

import java.util.List;

public record PersonaJuridicaCreateDTO(
    String razonSocial,
    String tipoOrganizacion,
    String rubro,
    String tipoDocumento,
    String nroDocumento,
    List<ContactoDTO> contactos,
    List<RepresentanteDTO> representantes
) {}
