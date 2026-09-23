package ar.edu.utn.frba.ddsi.donatrack_frontend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ViewRoutingConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");
        registry.addViewController("/donaciones").setViewName("donaciones");

        registry.addViewController("/auth/login").setViewName("auth/login");
        registry.addViewController("/auth/registrar").setViewName("auth/registrar");
        registry.addViewController("/auth/registrar-donante").setViewName("auth/registrar-donante");
        registry.addViewController("/auth/registrar-persona-fisica").setViewName("auth/registrar-persona-fisica");
        registry.addViewController("/auth/registrar-persona-juridica").setViewName("auth/registrar-persona-juridica");
        registry.addViewController("/auth/registrar-entidad").setViewName("auth/registrar-entidad");

        registry.addViewController("/admin/asignaciones").setViewName("admin/asignaciones");
        registry.addViewController("/admin/donaciones").setViewName("admin/donaciones");
        registry.addViewController("/admin/donantes").setViewName("admin/donantes");
        registry.addViewController("/admin/logistica").setViewName("admin/logistica");
        registry.addViewController("/admin/ranking").setViewName("admin/ranking");

        registry.addViewController("/donante/donaciones").setViewName("donante/donaciones");
        registry.addViewController("/donante/misiones-activas").setViewName("donante/misiones-activas");
        registry.addViewController("/donante/misiones-completadas").setViewName("donante/misiones-completadas");
        registry.addViewController("/donante/misiones-disponibles").setViewName("donante/misiones-disponibles");
        registry.addViewController("/donante/organizaciones").setViewName("donante/organizaciones");
        registry.addViewController("/donante/seguimiento").setViewName("donante/seguimiento");

        registry.addViewController("/entidad/donaciones-asignadas").setViewName("entidad/donaciones-asignadas");
        registry.addViewController("/entidad/notificaciones").setViewName("entidad/notificaciones");
        registry.addViewController("/entidad/registrar-necesidades").setViewName("entidad/registrar-necesidades");
        registry.addViewController("/entidad/seguimiento").setViewName("entidad/seguimiento");
    }
}
