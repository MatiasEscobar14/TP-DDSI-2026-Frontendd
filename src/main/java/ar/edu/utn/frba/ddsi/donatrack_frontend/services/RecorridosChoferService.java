package ar.edu.utn.frba.ddsi.donatrack_frontend.services;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.EntregasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.logistica.RutasApiClient;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.logistica.RutaDTO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecorridosChoferService {
    private final RutasApiClient rutas;
    private final EntregasApiClient entregasApiClient;
    public List<RutaDTO> listar() {
        return Objects.requireNonNull(rutas.listar(), "Respuesta de recorridos sin contenido");
    }
    public RutaDTO obtener(String id) { return Objects.requireNonNull(rutas.obtener(id), "Respuesta de ruta sin contenido"); }
    @SuppressWarnings("unchecked")
    private Map<String, String> tokens(HttpSession session) {
        Map<String, String> tokens = (Map<String, String>) session.getAttribute("chofer.inicios");
        if (tokens == null) { tokens = new HashMap<>(); session.setAttribute("chofer.inicios", tokens); }
        return tokens;
    }
    public String token(String id, HttpSession session) {
        synchronized (session) { return tokens(session).computeIfAbsent(id, ruta -> UUID.randomUUID().toString()); }
    }
    public void iniciar(String id, String usuario, String token, HttpSession session) {
        synchronized (session) {
            if (token == null || !token.equals(tokens(session).get(id)))
                throw new IllegalArgumentException("El formulario ya fue enviado o venció. Actualizá el recorrido antes de intentar nuevamente.");
            tokens(session).remove(id);
            rutas.iniciar(id, usuario);
        }
    }
    public void marcarNoRecibida(String idEntrega, String observacion, String usuarioResponsable) {
        entregasApiClient.marcarNoRecibida(idEntrega, observacion, usuarioResponsable);
    }
}
