package ar.edu.utn.frba.ddsi.donatrack_frontend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

@Configuration
public class RankingSecurityConfig {
    // Protección del formulario de generación, limitada al Flujo 8.
    @Bean
    @Order(1)
    public SecurityFilterChain rankingSecurityFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/admin/ranking", "/admin/ranking/**")
                .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("ADMIN"))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/auth/login?requerido=true"))
                        .accessDeniedHandler((request, response, error) -> response.sendError(403)))
                .build();
    }
}
