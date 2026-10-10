/*
 * Mapa de donaciones entregadas.
 *
 * Los marcadores salen de las mismas cards del listado (atributo data-detalle): así el mapa respeta
 * los filtros. Qué donaciones van al mapa lo decide DonacionesService (campo enMapa).
 * Necesita mapa.js (initDonationMap) y detalle-donacion.js (abrirDetalleDonacion) cargados antes.
 */
(function () {
  if (!document.getElementById('dt-map')) {
    return;
  }

  function crear(tag, className, texto) {
    var nodo = document.createElement(tag);
    nodo.className = className;
    if (texto != null) nodo.textContent = texto;
    return nodo;
  }

  function linea(icono, texto) {
    var p = crear('p', 'dt-map-tooltip-linea');
    p.append(crear('i', 'bi ' + icono), document.createTextNode(' ' + texto));
    return p;
  }

  // Tarjeta que aparece al pasar el mouse por un marcador. Se arma con textContent
  // porque los textos vienen de datos cargados por usuarios
  function tooltipDeDonacion(detalle) {
    var chips = crear('div', 'dt-map-tooltip-chips');
    chips.append(crear('span', 'dt-badge dt-badge-categoria', detalle.categoria),
      crear('span', 'dt-badge dt-badge-categoria', detalle.subcategoria));

    var cantidadBienes = detalle.bienes.length === 1 ? '1 bien' : detalle.bienes.length + ' bienes';
    var tarjeta = crear('div', 'dt-map-tooltip-tarjeta');
    tarjeta.append(
      crear('p', 'dt-map-tooltip-titulo', detalle.titulo),
      chips,
      linea('bi-building', detalle.entidad.nombre),
      linea('bi-geo-alt', detalle.entidad.ubicacion),
      linea('bi-box-seam', cantidadBienes),
      crear('p', 'dt-map-tooltip-accion', 'Hacé clic para ver el detalle')
    );
    return tarjeta;
  }

  initDonationMap('dt-map', Array.from(document.querySelectorAll('.dt-donation-card[data-detalle]'))
    .map(function (card) { return JSON.parse(card.dataset.detalle); })
    .filter(function (detalle) { return detalle.enMapa; })
    .map(function (detalle) {
      return {
        lat: detalle.entidad.latitud,
        lng: detalle.entidad.longitud,
        titulo: detalle.titulo,
        tooltip: tooltipDeDonacion(detalle),
        alHacerClic: function () { abrirDetalleDonacion(detalle); }
      };
    }));
})();
