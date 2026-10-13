package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EstadisticasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.PersonasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.BienCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.CambioEstadoDonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionCreateDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.RegistroDonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms.BienForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.forms.DonacionForm;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.OpcionDonanteDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AdminDonacionesService {

    // Prefijos del valor de OpcionDonanteDTO: el back recibe el id en un campo distinto segun el tipo de persona
    private static final String PREFIJO_HUMANA = "humana-";
    private static final String PREFIJO_JURIDICA = "juridica-";

    private final DonacionesApiClient donacionesApiClient;
    private final EstadisticasApiClient estadisticasApiClient;
    private final PersonasApiClient personasApiClient;

    public EstadisticasDTO obtenerEstadisticas() {
        return estadisticasApiClient.obtenerEstadisticas();
    }

    public List<OpcionDonanteDTO> obtenerDonantesHumanos() {
        return personasApiClient.obtenerPersonasHumanas().stream()
                .map(persona -> new OpcionDonanteDTO(PREFIJO_HUMANA + persona.id(),
                        Stream.of(persona.nombre(), persona.apellido())
                                .filter(parte -> parte != null && !parte.isBlank())
                                .collect(Collectors.joining(" "))))
                .toList();
    }

    public List<OpcionDonanteDTO> obtenerDonantesJuridicos() {
        return personasApiClient.obtenerPersonasJuridicas().stream()
                .map(persona -> new OpcionDonanteDTO(PREFIJO_JURIDICA + persona.id(), persona.razonSocial()))
                .toList();
    }

    public RegistroDonacionDTO registrar(DonacionForm form) {
        List<MultipartFile> fotos = new ArrayList<>();
        List<BienCreateDTO> bienes = form.getBienes().stream()
                .map(bien -> aBienCreate(bien, fotos))
                .toList();

        String donante = form.getDonante() != null ? form.getDonante() : "";
        DonacionCreateDTO donacion = new DonacionCreateDTO(
                form.getDescripcion(),
                bienes,
                idSiEmpiezaCon(donante, PREFIJO_HUMANA),
                idSiEmpiezaCon(donante, PREFIJO_JURIDICA));

        return donacionesApiClient.crear(donacion, fotos);
    }

    public void marcarVencida(Long id, String observacion) {
        String observacionLimpia = observacion != null && !observacion.isBlank() ? observacion.trim() : null;
        donacionesApiClient.cambiarEstado(id, new CambioEstadoDonacionDTO(EstadoDonacion.VENCIDA, observacionLimpia, null));
    }

    // Suma la foto del bien (si tiene) a fotos y la referencia por su posicion
    private BienCreateDTO aBienCreate(BienForm bien, List<MultipartFile> fotos) {
        Integer indiceFoto = null;
        if (bien.getFoto() != null && !bien.getFoto().isEmpty()) {
            fotos.add(bien.getFoto());
            indiceFoto = fotos.size() - 1;
        }
        return new BienCreateDTO(bien.getDescripcion(), bien.getSubCategoriaId(), bien.getEstaUsado(),
                bien.getFechaVencimiento(), bien.getUnidad(), bien.getCantidad(), indiceFoto);
    }

    // Un valor mal formado queda sin donante y lo rechaza el back
    private Long idSiEmpiezaCon(String valor, String prefijo) {
        if (!valor.startsWith(prefijo)) {
            return null;
        }
        try {
            return Long.valueOf(valor.substring(prefijo.length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
