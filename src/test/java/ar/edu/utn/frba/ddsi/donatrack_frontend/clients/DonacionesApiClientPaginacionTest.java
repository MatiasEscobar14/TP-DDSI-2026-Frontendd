package ar.edu.utn.frba.ddsi.donatrack_frontend.clients;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.DonacionesApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.reactive.function.client.*;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;

class DonacionesApiClientPaginacionTest {
    private DonacionesApiClient cliente(Function<ClientRequest, ClientResponse> respuesta) {
        return new DonacionesApiClient(WebClient.builder().baseUrl("http://simulado")
                .exchangeFunction(r -> Mono.just(respuesta.apply(r))).build());
    }
    private ClientResponse json(String cuerpo) {
        return ClientResponse.create(HttpStatus.OK).header("Content-Type", "application/json").body(cuerpo).build();
    }
    private String pagina(int n, boolean ultima, String contenido) {
        return "{\"content\":" + contenido + ",\"number\":" + n + ",\"size\":100,\"totalElements\":3,\"first\":false,\"totalPages\":2,\"last\":" + ultima + "}";
    }
    @Test void pendientesRecorreTodasLasPaginasConservandoFiltros() {
        var consultas = new ArrayList<ClientRequest>();
        var client = cliente(r -> { consultas.add(r); int n = consultas.size()-1;
            return json(pagina(n, n==1, n==0 ? "[{\"id\":9},{\"id\":8}]" : "[{\"id\":7}]")); });
        var filtro = new DonacionFiltroDTO(EstadoDonacion.EN_DEPOSITO, LocalDate.of(2026,12,1), null, 2L, 3L, "arroz");
        assertEquals(List.of(9L,8L,7L), client.obtener(filtro).stream().map(DonacionDTO::id).toList());
        assertEquals(2, consultas.size());
        for (int n=0;n<2;n++) {
            var q = UriComponentsBuilder.fromUri(consultas.get(n).url()).build().getQueryParams();
            assertEquals(Integer.toString(n), q.getFirst("page")); assertEquals("100",q.getFirst("size"));
            assertEquals("EN_DEPOSITO",q.getFirst("estado")); assertEquals("2026-12-01",q.getFirst("desde"));
            assertEquals("2",q.getFirst("categoriaId")); assertEquals("3",q.getFirst("subcategoriaId"));
            assertEquals("arroz",q.getFirst("texto"));
        }
    }
    @Test void landingSolicitaSoloTresSinConsultarLaSiguientePagina() {
        var consultas = new ArrayList<ClientRequest>();
        var client = cliente(r -> { consultas.add(r); return json(pagina(0,false,"[{\"id\":9},{\"id\":8},{\"id\":7},{\"id\":6}]")); });
        assertEquals(List.of(9L,8L,7L), client.obtener(new DonacionFiltroDTO(null,LocalDate.now().minusMonths(1),3,null,null,null))
                .stream().map(DonacionDTO::id).toList());
        assertEquals(1,consultas.size());
        var q=UriComponentsBuilder.fromUri(consultas.getFirst().url()).build().getQueryParams();
        assertEquals("3",q.getFirst("size")); assertEquals("3",q.getFirst("limite")); assertEquals("0",q.getFirst("page"));
    }
    @Test void paginaVaciaFinalizaYErrorPosteriorNoDevuelveUnaListaParcial() {
        assertTrue(cliente(r -> json(pagina(0,true,"[]"))).obtener(null).isEmpty());
        var count = new java.util.concurrent.atomic.AtomicInteger();
        var client = cliente(r -> count.getAndIncrement()==0 ? json(pagina(0,false,"[{\"id\":1}]")) : ClientResponse.create(HttpStatus.SERVICE_UNAVAILABLE).build());
        assertThrows(WebClientResponseException.class, () -> client.obtener(null));
    }
    @Test void endpointsDePersonaYEntidadSiguenLeyendoListas() {
        var rutas = new ArrayList<String>();
        var client = cliente(r -> { rutas.add(r.url().getPath()); assertNull(r.url().getQuery()); return json("[{\"id\":5}]"); });
        assertEquals(5L,client.obtenerDePersonaHumana(1L,null).getFirst().id());
        assertEquals(5L,client.obtenerDePersonaJuridica(2L,null).getFirst().id());
        assertEquals(5L,client.obtenerDeEntidad(3L,null).getFirst().id());
        assertEquals(List.of("/personas-humanas/1/donaciones","/personas-juridicas/2/donaciones","/entidades-beneficiarias/3/donaciones"),rutas);
    }
}
