package ar.edu.utn.frba.ddsi.donatrack_frontend.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

class ClientIpForwardingFilterTest {

    private final ClientIpForwardingFilter filter = new ClientIpForwardingFilter();
    private final AtomicReference<ClientRequest> enviada = new AtomicReference<>();
    private final ExchangeFunction next = req -> {
        enviada.set(req);
        return Mono.just(ClientResponse.create(HttpStatus.OK).build());
    };

    private ClientRequest request;

    @BeforeEach
    void setUp() {
        request = ClientRequest.create(HttpMethod.GET, URI.create("http://backend/api/recurso")).build();
    }

    @AfterEach
    void limpiarContexto() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void simularRequestEntrante(String remoteAddr, String realIp) {
        MockHttpServletRequest entrante = new MockHttpServletRequest();
        entrante.setRemoteAddr(remoteAddr);
        if (realIp != null) {
            entrante.addHeader("X-Real-IP", realIp);
        }
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(entrante));
    }

    @Test
    void sinRequestEntranteNoAgregaHeader() {
        filter.filter(request, next).block();

        assertThat(enviada.get()).isSameAs(request);
        assertThat(enviada.get().headers().containsHeader("X-Forwarded-For")).isFalse();
    }

    @Test
    void usaXRealIpCuandoEstaPresente() {
        simularRequestEntrante("172.18.0.5", "203.0.113.10");

        filter.filter(request, next).block();

        assertThat(enviada.get().headers().getFirst("X-Forwarded-For")).isEqualTo("203.0.113.10");
    }

    @Test
    void usaRemoteAddrCuandoNoHayXRealIp() {
        simularRequestEntrante("198.51.100.7", null);

        filter.filter(request, next).block();

        assertThat(enviada.get().headers().getFirst("X-Forwarded-For")).isEqualTo("198.51.100.7");
    }

    @Test
    void usaRemoteAddrCuandoXRealIpEstaEnBlanco() {
        simularRequestEntrante("198.51.100.7", "   ");

        filter.filter(request, next).block();

        assertThat(enviada.get().headers().getFirst("X-Forwarded-For")).isEqualTo("198.51.100.7");
    }

    @Test
    void reemplazaXForwardedForExistente() {
        simularRequestEntrante("198.51.100.7", "203.0.113.10");
        ClientRequest conHeaderPrevio = ClientRequest.from(request)
                .header("X-Forwarded-For", "1.2.3.4")
                .build();

        filter.filter(conHeaderPrevio, next).block();

        assertThat(enviada.get().headers().get("X-Forwarded-For")).containsExactly("203.0.113.10");
    }

    @Test
    void conservaMetodoUrlYOtrosHeaders() {
        simularRequestEntrante("198.51.100.7", null);
        ClientRequest conAuth = ClientRequest.from(request)
                .header("Authorization", "Bearer token")
                .build();

        filter.filter(conAuth, next).block();

        ClientRequest resultado = enviada.get();
        assertThat(resultado.method()).isEqualTo(HttpMethod.GET);
        assertThat(resultado.url()).isEqualTo(URI.create("http://backend/api/recurso"));
        assertThat(resultado.headers().getFirst("Authorization")).isEqualTo("Bearer token");
    }
}
