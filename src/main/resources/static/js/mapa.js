var __dtMapRegistry = {};

// opciones.mantenerVista: si es true y el mapa ya existía, no se re-centra
// (útil para refrescos periódicos donde el usuario pudo haber movido el mapa).
function initDonationMap(containerId, markers, opciones) {
  opciones = opciones || {};
  var entry = __dtMapRegistry[containerId];
  var yaExistia = !!entry;

  if (!entry) {
    // Vista inicial: Argentina completa
    var map = L.map(containerId).setView([-38.4, -63.6], 4);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
      maxZoom: 18
    }).addTo(map);

    var markersLayer = L.layerGroup().addTo(map);
    entry = __dtMapRegistry[containerId] = { map: map, markersLayer: markersLayer };
  } else {
    // El contenedor ya tenía un mapa (ej. un modal que se reabre con otro camión):
    // no se puede volver a hacer L.map() sobre el mismo div, así que se reutiliza
    // la instancia existente y solo se actualizan los marcadores.
    entry.markersLayer.clearLayers();
    entry.map.invalidateSize();
  }

  markers.forEach(function (m) {
    var marker = L.marker([m.lat, m.lng]).addTo(entry.markersLayer);

    if (m.alHacerClic) {
      var tooltip = m.tooltip;
      if (!tooltip) {
        tooltip = document.createElement('span');
        tooltip.textContent = m.titulo;
      }
      // direction 'auto': abre tooltip a la izquierda o a la derecha según dónde haya lugar en el mapa
      marker.bindTooltip(tooltip, { direction: 'auto', offset: [0, -20], opacity: 1, className: 'dt-map-tooltip' })
        .on('click', m.alHacerClic);
    } else {
      marker.bindPopup('<strong>' + m.titulo + '</strong><br>' + m.detalle);
    }
  });

  if (yaExistia && opciones.mantenerVista) {
    return;
  }

  if (markers.length === 1) {
    entry.map.setView([markers[0].lat, markers[0].lng], 12);
  } else if (markers.length > 1) {
    // Amplio margen por tooltip al hacer hover sobre donaciones del mapa
    entry.map.fitBounds(markers.map(function (m) { return [m.lat, m.lng]; }),
      { paddingTopLeft: [60, 130], paddingBottomRight: [60, 40] });
  }
}
