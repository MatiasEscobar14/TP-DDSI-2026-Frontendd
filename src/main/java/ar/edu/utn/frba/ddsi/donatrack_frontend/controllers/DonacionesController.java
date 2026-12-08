package ar.edu.utn.frba.ddsi.donatrack_frontend.controllers;

import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.DonacionFiltroDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donatrack_frontend.dto.donaciones.PaginaDonacionesDTO;
import ar.edu.utn.frba.ddsi.donatrack_frontend.services.DonacionesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/donaciones")
@RequiredArgsConstructor
public class DonacionesController {

    private final DonacionesService donacionesService;

    @GetMapping
    public String listarDonaciones(
            @ModelAttribute("filtro") DonacionFiltroDTO filtro,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        PaginaDonacionesDTO pagina = donacionesService.buscarPagina(filtro, page, size);
        model.addAttribute("pagina", pagina);
        model.addAttribute("donaciones", donacionesService.mapearDetalles(pagina));
        model.addAttribute("estados", EstadoDonacion.values());
        model.addAttribute("categorias", donacionesService.obtenerCategorias());
        model.addAttribute("subcategorias", donacionesService.obtenerSubCategorias(filtro.categoriaId()));
        return "donaciones";
    }
}