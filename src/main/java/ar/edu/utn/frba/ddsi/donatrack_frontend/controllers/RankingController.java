package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.IncentivosService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.YearMonth;
import java.time.ZoneId;

@Controller
@RequestMapping("/admin/ranking")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RankingController {
    private final IncentivosService service;
    private YearMonth actual() { return YearMonth.now(ZoneId.of("America/Argentina/Buenos_Aires")); }

    @GetMapping
    public String ranking(@RequestParam(required = false) Integer anio, @RequestParam(required = false) Integer mes,
                          @RequestParam(defaultValue = "0") int pagina, Model model) {
        YearMonth actual = actual();
        model.addAttribute("anio", anio == null ? actual.getYear() : anio);
        model.addAttribute("mes", mes == null ? actual.getMonthValue() : mes);
        model.addAttribute("pagina", Math.max(0, pagina));
        try {
            if ((anio == null) != (mes == null)) throw new IllegalArgumentException();
            YearMonth periodo = anio == null ? actual : periodo(anio, mes);
            if (periodo.isAfter(actual) || pagina < 0) throw new IllegalArgumentException();
            model.addAttribute("puedeGenerar", periodo.isBefore(actual));
            model.addAttribute("ranking", periodo.equals(actual) ? service.obtenerActual()
                    : service.obtenerRanking(periodo.getYear(), periodo.getMonthValue()));
        } catch (WebClientResponseException.NotFound ex) {
            model.addAttribute("sinRanking", true);
        } catch (IllegalArgumentException | java.time.DateTimeException ex) {
            model.addAttribute("errorRanking", "Elegí un mes y año válidos, no posteriores al actual, y una página no negativa.");
        } catch (RuntimeException ex) {
            IncentivosController.propagarSeguridad(ex);
            model.addAttribute("errorRanking", "No pudimos consultar el ranking. Volvé a intentar.");
        }
        IncentivosController.cargar(model, "historial", "errorHistorial",
                () -> service.obtenerHistorial(Math.max(0, pagina)));
        return "admin/ranking";
    }

    @PostMapping("/generar")
    public String generar(@RequestParam int anio, @RequestParam int mes, RedirectAttributes redirect) {
        redirect.addAttribute("anio", anio);
        redirect.addAttribute("mes", mes);
        try {
            if (!periodo(anio, mes).isBefore(actual())) throw new IllegalArgumentException();
            service.generarRanking(anio, mes);
            redirect.addFlashAttribute("exitoRanking", "Ranking generado correctamente. Si ya existía, se conservó el resultado guardado.");
        } catch (IllegalArgumentException | java.time.DateTimeException ex) {
            redirect.addFlashAttribute("errorGeneracion", "Sólo se pueden generar rankings de meses cerrados válidos.");
        } catch (RuntimeException ex) {
            IncentivosController.propagarSeguridad(ex);
            redirect.addFlashAttribute("errorGeneracion", "No pudimos confirmar la generación. Consultá el período antes de reintentar.");
        }
        return "redirect:/admin/ranking";
    }

    private YearMonth periodo(int anio, int mes) {
        if (anio < 1 || anio > 9999) throw new IllegalArgumentException();
        return YearMonth.of(anio, mes);
    }
}
