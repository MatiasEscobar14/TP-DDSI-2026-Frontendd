package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.EstadisticasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadisticasDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.SubCategoriaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.DonacionDestacadaDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.vistas.ResumenLandingDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.net.ConnectException;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LandingServiceTest {

    private static final EstadisticasDTO ESTADISTICAS = new EstadisticasDTO(10, 4, 3, 7, 2);

    @Mock
    private DonacionesApiClient donacionesApiClient;

    @Mock
    private EstadisticasApiClient estadisticasApiClient;

    @InjectMocks
    private LandingService landingService;

    @Test
    void conDatosArmaElResumenConLasDonacionesRecientesDelUltimoMes() {
        when(estadisticasApiClient.obtenerEstadisticas()).thenReturn(ESTADISTICAS);
        when(donacionesApiClient.obtener(null, LocalDate.now().minusMonths(1), 3)).thenReturn(List.of(
                donacion("Arroz para comedor", new SubCategoriaDTO(3L, "Arroz", "Alimentos")),
                donacion("Camisas escolares", new SubCategoriaDTO(1L, "Camisa", "Ropa"))
        ));

        ResumenLandingDTO resumen = landingService.obtenerResumen();

        assertThat(resumen.disponible()).isTrue();
        assertThat(resumen.estadisticas()).isEqualTo(ESTADISTICAS);
        assertThat(resumen.destacadas()).containsExactly(
                new DonacionDestacadaDTO("Arroz para comedor", "Alimentos"),
                new DonacionDestacadaDTO("Camisas escolares", "Ropa")
        );
        verify(donacionesApiClient).obtener(null, LocalDate.now().minusMonths(1), 3);
    }

    @Test
    void sinDonacionesRecientesQuedaDisponibleConListaVacia() {
        when(estadisticasApiClient.obtenerEstadisticas()).thenReturn(new EstadisticasDTO(0, 0, 0, 0, 0));
        when(donacionesApiClient.obtener(null, LocalDate.now().minusMonths(1), 3)).thenReturn(List.of());

        ResumenLandingDTO resumen = landingService.obtenerResumen();

        assertThat(resumen.disponible()).isTrue();
        assertThat(resumen.destacadas()).isEmpty();
    }

    @Test
    void donacionSinSubcategoriaSeMuestraSinCategoria() {
        when(estadisticasApiClient.obtenerEstadisticas()).thenReturn(ESTADISTICAS);
        when(donacionesApiClient.obtener(null, LocalDate.now().minusMonths(1), 3))
                .thenReturn(List.of(donacion("Donación sin subcategoría", null)));

        ResumenLandingDTO resumen = landingService.obtenerResumen();

        assertThat(resumen.destacadas()).containsExactly(new DonacionDestacadaDTO("Donación sin subcategoría", null));
    }

    @Test
    void siElServicioNoRespondeLaLandingQuedaNoDisponible() {
        when(estadisticasApiClient.obtenerEstadisticas()).thenThrow(new WebClientRequestException(
                new ConnectException("Connection refused"), HttpMethod.GET, URI.create("http://localhost:8080"), HttpHeaders.EMPTY));

        ResumenLandingDTO resumen = landingService.obtenerResumen();

        assertThat(resumen.disponible()).isFalse();
        assertThat(resumen.estadisticas()).isNull();
        assertThat(resumen.destacadas()).isEmpty();
    }

    @Test
    void siFallaLaConsultaDeDonacionesLaLandingQuedaNoDisponible() {
        when(estadisticasApiClient.obtenerEstadisticas()).thenReturn(ESTADISTICAS);
        when(donacionesApiClient.obtener(null, LocalDate.now().minusMonths(1), 3))
                .thenThrow(WebClientResponseException.create(500, "Internal Server Error", HttpHeaders.EMPTY, new byte[0], null));

        ResumenLandingDTO resumen = landingService.obtenerResumen();

        assertThat(resumen.disponible()).isFalse();
        assertThat(resumen.estadisticas()).isNull();
        assertThat(resumen.destacadas()).isEmpty();
    }

    private DonacionDTO donacion(String descripcion, SubCategoriaDTO subCategoria) {
        LocalDateTime ahora = LocalDateTime.now();
        return new DonacionDTO(1L, subCategoria, descripcion, List.of(), "Juan Perez",
                EstadoDonacion.EN_DEPOSITO, ahora, ahora);
    }
}
