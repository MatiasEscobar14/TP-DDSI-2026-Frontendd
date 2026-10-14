package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EntidadesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.PersonasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EntidadDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PersonaHumanaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.ContactoDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.registro.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.EncabezadoDonanteDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.OrganizacionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DonanteService {

    private static final DonacionFiltroDTO SIN_FILTROS = new DonacionFiltroDTO(null, null, null, null, null, null);

    private final DonacionesService donacionesService;
    private final PersonasApiClient personasApiClient;
    private final EntidadesApiClient entidadesApiClient;

    public EncabezadoDonanteDTO obtenerEncabezado(RolDTO rol, Long donanteId) {
        List<DonacionDTO> donaciones = donacionesService.obtenerDelDonante(rol, donanteId, SIN_FILTROS);
        return new EncabezadoDonanteDTO(
                nombreDelDonante(rol, donanteId),
                donaciones.size(),
                contarEnEstado(donaciones, EstadoDonacion.ENTREGADA),
                contarEnEstado(donaciones, EstadoDonacion.EN_TRASLADO));
    }

    public List<OrganizacionDTO> obtenerOrganizaciones() {
        return entidadesApiClient.obtenerEntidades().stream()
                .sorted(Comparator.comparing(EntidadDTO::razonSocial, String.CASE_INSENSITIVE_ORDER))
                .map(this::aOrganizacion)
                .toList();
    }

    private String nombreDelDonante(RolDTO rol, Long donanteId) {
        if (rol == RolDTO.DONANTE_JURIDICO) {
            return personasApiClient.obtenerPersonaJuridica(donanteId).razonSocial();
        }
        PersonaHumanaDTO persona = personasApiClient.obtenerPersonaHumana(donanteId);
        return Stream.of(persona.nombre(), persona.apellido())
                .filter(parte -> parte != null && !parte.isBlank())
                .collect(Collectors.joining(" "));
    }

    private long contarEnEstado(List<DonacionDTO> donaciones, EstadoDonacion estado) {
        return donaciones.stream().filter(donacion -> donacion.estado() == estado).count();
    }

    private OrganizacionDTO aOrganizacion(EntidadDTO entidad) {
        ContactoDTO contacto = contactoPrincipal(entidad.contactosRepresentantes());
        return new OrganizacionDTO(
                entidad.razonSocial(),
                ubicacion(entidad.ubicacion()),
                contacto != null ? contacto.detalle() : null,
                contacto != null ? iconoDeContacto(contacto.tipoContacto()) : null,
                Objects.requireNonNullElse(entidad.necesidadesPendientes(), 0));
    }

    private ContactoDTO contactoPrincipal(List<ContactoDTO> contactos) {
        if (contactos == null || contactos.isEmpty()) {
            return null;
        }
        return contactos.stream()
                .filter(contacto -> Boolean.TRUE.equals(contacto.esPredeterminado()))
                .findFirst()
                .orElse(contactos.getFirst());
    }

    private String ubicacion(UbicacionDTO ubicacion) {
        if (ubicacion == null) {
            return null;
        }
        return Stream.of(ubicacion.ciudad(), ubicacion.provincia())
                .filter(parte -> parte != null && !parte.isBlank())
                .distinct()
                .collect(Collectors.joining(", "));
    }

    // Íconos de Bootstrap Icons según TipoContacto del back (CORREO, SMS, WHATSAPP)
    private String iconoDeContacto(String tipoContacto) {
        if ("WHATSAPP".equals(tipoContacto)) {
            return "bi-whatsapp";
        }
        if ("SMS".equals(tipoContacto)) {
            return "bi-chat-dots";
        }
        return "bi-envelope";
    }
}
