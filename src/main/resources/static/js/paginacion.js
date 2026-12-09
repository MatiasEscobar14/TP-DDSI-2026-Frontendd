(function () {
    function inicializarPaginacion() {
        document.querySelectorAll("[data-paginacion]").forEach(function (contenedor) {
            var elementos = Array.from(contenedor.children);
            var paginaActual = 1;
            var tamanioPagina = Number(contenedor.dataset.tamanioPagina) || 5;

            var controles = document.createElement("div");
            controles.className = "d-flex justify-content-between align-items-center flex-wrap gap-2 mt-3";

            var resumen = document.createElement("span");
            resumen.className = "small text-muted";
            resumen.setAttribute("role", "status");
            resumen.setAttribute("aria-live", "polite");

            var acciones = document.createElement("div");
            acciones.className = "d-flex align-items-center gap-2";

            var selector = document.createElement("select");
            selector.className = "form-select form-select-sm w-auto";
            selector.setAttribute("aria-label", "Registros por página");
            [5, 10, 20, 50].forEach(function (tamanio) {
                var opcion = document.createElement("option");
                opcion.value = tamanio;
                opcion.textContent = tamanio + " por página";
                opcion.selected = tamanio === tamanioPagina;
                selector.appendChild(opcion);
            });

            var navegacion = document.createElement("nav");
            navegacion.setAttribute("aria-label", "Paginación de registros");
            var listaBotones = document.createElement("ul");
            listaBotones.className = "pagination pagination-sm mb-0";

            function crearBoton(etiqueta, ariaLabel, alHacerClick) {
                var item = document.createElement("li");
                item.className = "page-item";
                var boton = document.createElement("button");
                boton.className = "page-link";
                boton.type = "button";
                boton.textContent = etiqueta;
                boton.setAttribute("aria-label", ariaLabel);
                boton.addEventListener("click", alHacerClick);
                item.appendChild(boton);
                listaBotones.appendChild(item);
                return { item: item, boton: boton };
            }

            var anterior = crearBoton("Anterior", "Página anterior", function () {
                if (paginaActual > 1) {
                    paginaActual -= 1;
                    actualizar();
                }
            });
            var siguiente = crearBoton("Siguiente", "Página siguiente", function () {
                if (paginaActual < cantidadPaginas()) {
                    paginaActual += 1;
                    actualizar();
                }
            });

            function cantidadPaginas() {
                return Math.max(1, Math.ceil(elementos.length / tamanioPagina));
            }

            function actualizar() {
                var paginas = cantidadPaginas();
                paginaActual = Math.min(paginaActual, paginas);
                var inicio = (paginaActual - 1) * tamanioPagina;
                var fin = Math.min(inicio + tamanioPagina, elementos.length);

                elementos.forEach(function (elemento, indice) {
                    elemento.hidden = indice < inicio || indice >= fin;
                });

                resumen.textContent = elementos.length === 0
                    ? "No hay registros"
                    : "Mostrando " + (inicio + 1) + "-" + fin + " de " + elementos.length + " registros";
                anterior.boton.disabled = paginaActual === 1;
                anterior.item.classList.toggle("disabled", paginaActual === 1);
                siguiente.boton.disabled = paginaActual === paginas;
                siguiente.item.classList.toggle("disabled", paginaActual === paginas);
            }

            selector.addEventListener("change", function () {
                tamanioPagina = Number(selector.value);
                paginaActual = 1;
                actualizar();
            });

            navegacion.appendChild(listaBotones);
            acciones.appendChild(selector);
            acciones.appendChild(navegacion);
            controles.appendChild(resumen);
            controles.appendChild(acciones);
            var posicionControles = contenedor.tagName === "TBODY"
                ? contenedor.closest(".table-responsive") || contenedor.closest("table")
                : contenedor;
            posicionControles.insertAdjacentElement("afterend", controles);
            actualizar();
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", inicializarPaginacion);
    } else {
        inicializarPaginacion();
    }
})();
