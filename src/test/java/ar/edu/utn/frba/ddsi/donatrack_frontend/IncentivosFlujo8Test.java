package ar.edu.utn.frba.ddsi.donatrack_frontend;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.auth.RolDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.security.*;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.IncentivosService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.time.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

@SpringBootTest
class IncentivosFlujo8Test {
    @Autowired WebApplicationContext context;
    @MockitoBean IncentivosService service;
    MockMvc mvc;
    UsuarioAuthenticationToken humano;
    @BeforeEach void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        var u = UsuarioAutenticado.builder().usuarioId(99L).donanteId(7L).rol(RolDTO.DONANTE_HUMANO).username("Donante").build();
        humano = new UsuarioAuthenticationToken(u, "", List.of(new SimpleGrantedAuthority("ROLE_DONANTE_HUMANO")));
        when(service.obtenerDonante(any())).thenReturn(new DonanteIncentivosResponse(7L,"Colaborador",
                new DonanteIncentivosResponse.ProgresoCategoria("Colaborador",null,List.of(new DonanteIncentivosResponse.MisionRequerida(1L,"Primera misión")))));
    }
    @Test void renderizaImpactoConDatosYNulos() throws Exception {
        when(service.obtenerMetricas(any())).thenReturn(new MetricasResponse(3,2,1,Map.of("2026-10",1,"2026-11",2),1,1,100.0,2,1,4,"2026-11"));
        mvc.perform(get("/donante/mi-impacto").with(authentication(humano))).andExpect(status().isOk())
            .andExpect(content().string(containsString("Evolución mensual"))).andExpect(content().string(containsString("#4")));
        when(service.obtenerMetricas(any())).thenReturn(new MetricasResponse(0,0,0,null,0,0,null,null,null,null,"2026-11"));
        mvc.perform(get("/donante/mi-impacto").with(authentication(humano))).andExpect(status().isOk())
            .andExpect(content().string(containsString("Sin posición"))).andExpect(content().string(containsString("no está disponible")));
    }
    @Test void renderizaMisionesEInsigniasYNoOcultaErrores() throws Exception {
        when(service.obtenerMisiones(any())).thenReturn(List.of(
            new MisionResponse(1L,"Primera misión",EstadoMision.EN_CURSO,1,LocalDateTime.now(),null,3,2,true,false,"Colaborador","Colaborador",null),
            new MisionResponse(2L,"Siguiente",EstadoMision.DISPONIBLE,0,null,null,5,5,false,true,"Colaborador","Colaborador",null),
            new MisionResponse(3L,"Cumplida",EstadoMision.COMPLETADA,1,null,LocalDateTime.now(),1,0,false,false,"Colaborador","Colaborador",null)));
        when(service.obtenerInsignias(any())).thenReturn(List.of(new InsigniaResponse("Primer paso","Gracias",LocalDate.now())));
        for (String ruta : List.of("activas","disponibles","completadas")) {
            mvc.perform(get("/donante/misiones-"+ruta).with(authentication(humano))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Primer paso"))).andExpect(content().string(containsString("Progreso de categoría")));
        }
        when(service.obtenerMisiones(any())).thenThrow(new IllegalStateException("timeout"));
        mvc.perform(get("/donante/misiones-activas").with(authentication(humano))).andExpect(status().isOk())
            .andExpect(model().attributeExists("errorMisiones")).andExpect(model().attributeDoesNotExist("misiones"));
    }
    @Test void renderizaRankingHistorialYGeneracionConCsrf() throws Exception {
        var actual=YearMonth.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        var cerrado=actual.minusMonths(1);
        var p=new RankingDTO.Posicion(1,7L,"Ana",3);
        when(service.obtenerActual()).thenReturn(new RankingDTO(actual.getYear(),actual.getMonthValue(),LocalDateTime.now(),true,List.of(p),List.of(p)));
        when(service.obtenerHistorial(0)).thenReturn(new HistorialRankingsResponse(List.of(new HistorialRankingsResponse.Resumen(cerrado.getYear(),cerrado.getMonthValue(),LocalDateTime.now())),0,2,true,false));
        mvc.perform(get("/admin/ranking").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
            .andExpect(content().string(containsString("Ana"))).andExpect(content().string(containsString("Siguiente")));
        when(service.obtenerRanking(cerrado.getYear(),cerrado.getMonthValue())).thenThrow(WebClientResponseException.create(404,"",null,null,null));
        mvc.perform(get("/admin/ranking").param("anio",""+cerrado.getYear()).param("mes",""+cerrado.getMonthValue()).with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(content().string(containsString("Confirmo la generación"))).andExpect(content().string(containsString("_csrf")));
        mvc.perform(post("/admin/ranking/generar").param("anio",""+cerrado.getYear()).param("mes",""+cerrado.getMonthValue()).with(user("admin").roles("ADMIN")))
            .andExpect(status().isForbidden());
        mvc.perform(post("/admin/ranking/generar").param("anio",""+cerrado.getYear()).param("mes",""+cerrado.getMonthValue()).with(user("admin").roles("ADMIN")).with(csrf()))
            .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("exitoRanking"));
        verify(service).generarRanking(cerrado.getYear(),cerrado.getMonthValue());
        mvc.perform(get("/admin/ranking").with(authentication(humano))).andExpect(status().isForbidden());
    }
    @Test void perfilFaltanteYPermisosNoSeDisfrazanDeVacios() throws Exception {
        humano.getPrincipal().setDonanteId(null);
        mvc.perform(get("/donante/mi-impacto").with(authentication(humano))).andExpect(status().isOk())
            .andExpect(model().attribute("perfilFaltante",true));
        verify(service,never()).obtenerMetricas(any());
        humano.getPrincipal().setDonanteId(7L);
        when(service.obtenerMetricas(any())).thenThrow(WebClientResponseException.create(403,"",null,null,null));
        mvc.perform(get("/donante/mi-impacto").with(authentication(humano))).andExpect(status().isForbidden());
    }
}
