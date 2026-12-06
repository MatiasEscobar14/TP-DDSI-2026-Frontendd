package ar.edu.utn.frba.ddsi.donatrack_frontend.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

@Component
public class ClientIpForwardingFilter implements ExchangeFilterFunction {

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return next.exchange(request);
        }

        HttpServletRequest entrante = attrs.getRequest();

        String realIp = entrante.getHeader("X-Real-IP");
        String ip = (realIp == null || realIp.isBlank()) ? entrante.getRemoteAddr() : realIp;

        return next.exchange(ClientRequest.from(request).headers(h -> h.set("X-Forwarded-For", ip)).build());
    }
}
