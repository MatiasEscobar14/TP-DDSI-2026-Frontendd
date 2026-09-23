var __dtMapRegistry = {};

function initDonationMap(containerId, markers) {
  var entry = __dtMapRegistry[containerId];

  if (!entry) {
    var map = L.map(containerId).setView([39.5, -98.35], 4);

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
    L.marker([m.lat, m.lng])
      .addTo(entry.markersLayer)
      .bindPopup('<strong>' + m.titulo + '</strong><br>' + m.detalle);
  });

  if (markers.length === 1) {
    entry.map.setView([markers[0].lat, markers[0].lng], 12);
  }
}
