package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.EntregaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.PaginaEntregasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecepcionService {
    private static final int TAMANO_PAGINA_RECEPCIONES = 100;
    private static final DonacionFiltroDTO SIN_FILTROS = new DonacionFiltroDTO(null, null, null, null, null, null);
    private static final String ENTREGA_ENTREGADA = "ENTREGADA";

    private final DonacionesApiClient donacionesApiClient;
    private final EntregasApiClient entregasApiClient;

    // Vacío si el usuario no puede ver la donación o si no tiene una entrega confirmada
    public Optional<ResponseEntity<byte[]>> obtenerFoto(UsuarioAutenticado usuario, Long idDonacion, int indice) {
        if (!puedeVer(usuario, idDonacion)) {
            return Optional.empty();
        }
        return buscarUltimaEntregaEntregada(idDonacion)
                .map(entrega -> entregasApiClient.obtenerFoto(entrega.getId(), indice));
    }

    private boolean puedeVer(UsuarioAutenticado usuario, Long idDonacion) {
        if (usuario.getRol() == null) {
            return false;
        }
        List<DonacionDTO> propias = switch (usuario.getRol()) {
            case ADMIN -> null;
            case ENTIDAD_BENEFICIARIA -> usuario.getEntidadId() == null ? List.of()
                    : donacionesApiClient.obtenerDeEntidad(usuario.getEntidadId(), SIN_FILTROS);
            case DONANTE_HUMANO -> usuario.getDonanteId() == null ? List.of()
                    : donacionesApiClient.obtenerDePersonaHumana(usuario.getDonanteId(), SIN_FILTROS);
            case DONANTE_JURIDICO -> usuario.getDonanteId() == null ? List.of()
                    : donacionesApiClient.obtenerDePersonaJuridica(usuario.getDonanteId(), SIN_FILTROS);
            case DONANTE, CHOFER -> List.of();
        };
        return propias == null || propias.stream().anyMatch(donacion -> idDonacion.equals(donacion.id()));
    }
    private Optional<EntregaDTO> buscarUltimaEntregaEntregada(Long idDonacion) {
        int paginaActual = 0;
        EntregaDTO ultimaEncontrada = null;

        while (true) {
            PaginaEntregasDTO pagina = entregasApiClient.obtenerEntregas(paginaActual, TAMANO_PAGINA_RECEPCIONES);
            if (pagina == null || pagina.getContent() == null || pagina.getContent().isEmpty()) {
                break;
            }

            for (EntregaDTO entrega : pagina.getContent()) {
                if (idDonacion.equals(entrega.getIdDonacion()) && ENTREGA_ENTREGADA.equals(entrega.getEstado())) {
                    ultimaEncontrada = entrega;
                }
            }

            if (pagina.isLast()) {
                break;
            }
            paginaActual++;
        }

        return Optional.ofNullable(ultimaEncontrada);
    }
}
