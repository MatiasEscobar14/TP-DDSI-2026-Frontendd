// Seguimiento en vivo de camiones por patente (vistas de donante y entidad).
// Reutiliza initDonationMap (mapa.js), igual que la vista de logística del admin.
function initSeguimientoCamiones(config) {
  var INTERVALO_MS = config.intervaloMs || 10000;
  var endpoint = config.endpoint.replace(/\/$/, '');
  var storageKey = config.storageKey;

  var form = document.getElementById(config.formId);
  var input = document.getElementById(config.inputId);
  var lista = document.getElementById(config.listaId);
  var errorEl = document.getElementById(config.errorId);
  var actualizadoEl = document.getElementById(config.actualizadoId);

  var patentes = cargarPatentes();
  var datos = {}; // patente -> CamionDTO | null (no encontrado)

  function cargarPatentes() {
    try {
      var guardadas = JSON.parse(localStorage.getItem(storageKey) || '[]');
      return Array.isArray(guardadas) ? guardadas : [];
    } catch (e) {
      return [];
    }
  }

  function guardarPatentes() {
    localStorage.setItem(storageKey, JSON.stringify(patentes));
  }

  function normalizar(patente) {
    return (patente || '').replace(/\s+/g, '').toUpperCase();
  }

  function escapar(texto) {
    var span = document.createElement('span');
    span.textContent = texto == null ? '' : String(texto);
    return span.innerHTML;
  }

  function mostrarError(mensaje) {
    if (!errorEl) return;
    errorEl.textContent = mensaje || '';
    errorEl.classList.toggle('d-none', !mensaje);
  }

  function consultar(patente) {
    return fetch(endpoint + '/' + encodeURIComponent(patente), {
      headers: { 'Accept': 'application/json' },
      credentials: 'same-origin'
    }).then(function (res) {
      if (res.status === 404) return null;
      var tipo = res.headers.get('content-type') || '';
      if (!res.ok || tipo.indexOf('application/json') === -1) {
        throw new Error('Respuesta inesperada (' + res.status + ')');
      }
      return res.json();
    });
  }

  function tieneUbicacion(c) {
    return c && typeof c.latitud === 'number' && typeof c.longitud === 'number';
  }

  function renderMapa(mantenerVista) {
    var marcadores = patentes
      .map(function (p) { return datos[p]; })
      .filter(tieneUbicacion)
      .map(function (c) {
        var detalle = [];
        if (c.conductor) detalle.push('Conductor: ' + escapar(c.conductor));
        if (c.descripcionDonacion) detalle.push(escapar(c.descripcionDonacion));
        if (c.entidadDestino) detalle.push('Destino: ' + escapar(c.entidadDestino));
        if (c.eta) detalle.push('ETA ' + escapar(c.eta));
        return {
          lat: c.latitud,
          lng: c.longitud,
          titulo: escapar(c.patente),
          detalle: detalle.join(' &middot; ') || (c.estaEnDeposito ? 'En depósito' : 'En traslado')
        };
      });
    initDonationMap(config.mapaId, marcadores, { mantenerVista: mantenerVista });
  }

  function renderLista() {
    lista.innerHTML = '';

    if (patentes.length === 0) {
      var vacio = document.createElement('p');
      vacio.className = 'small text-muted mb-0';
      vacio.textContent = 'Todavía no agregaste camiones. Ingresá una patente para empezar a seguirlo.';
      lista.appendChild(vacio);
      return;
    }

    patentes.forEach(function (patente) {
      var c = datos[patente];
      var item = document.createElement('div');
      item.className = 'list-group-item d-flex justify-content-between align-items-center px-0';

      var info = document.createElement('div');
      var titulo = document.createElement('p');
      titulo.className = 'fw-semibold mb-1';
      titulo.textContent = patente + (c && c.descripcionDonacion ? ' · ' + c.descripcionDonacion : '');
      var sub = document.createElement('p');
      sub.className = 'small text-muted mb-0';
      if (c === undefined) {
        sub.textContent = 'Consultando…';
      } else if (c === null) {
        sub.textContent = 'No se encontró un camión con esa patente.';
      } else {
        var partes = [];
        partes.push('Conductor: ' + (c.conductor || '-'));
        partes.push('ETA: ' + (c.eta || '-'));
        if (!tieneUbicacion(c)) partes.push('Sin ubicación disponible');
        sub.textContent = partes.join(' · ');
      }
      info.appendChild(titulo);
      info.appendChild(sub);

      var acciones = document.createElement('div');
      acciones.className = 'd-flex align-items-center gap-2';
      if (c) {
        var badge = document.createElement('span');
        badge.className = 'dt-badge ' + (c.estaEnDeposito ? 'dt-badge-en-deposito' : 'dt-badge-en-traslado');
        badge.textContent = c.estaEnDeposito ? 'En Depósito' : 'En Traslado';
        acciones.appendChild(badge);
      }
      var quitar = document.createElement('button');
      quitar.type = 'button';
      quitar.className = 'btn btn-outline-danger btn-sm';
      quitar.title = 'Dejar de seguir';
      quitar.innerHTML = '<i class="bi bi-x-lg"></i>';
      quitar.addEventListener('click', function () { quitarPatente(patente); });
      acciones.appendChild(quitar);

      item.appendChild(info);
      item.appendChild(acciones);
      lista.appendChild(item);
    });
  }

  function marcarActualizado() {
    if (!actualizadoEl) return;
    actualizadoEl.textContent = 'Actualizado ' + new Date().toLocaleTimeString();
  }

  function refrescar(mantenerVista) {
    if (patentes.length === 0) {
      renderLista();
      renderMapa(mantenerVista);
      return Promise.resolve();
    }
    return Promise.all(patentes.map(function (p) {
      return consultar(p)
        .then(function (camion) { datos[p] = camion; })
        .catch(function () { /* conserva el último dato conocido */ });
    })).then(function () {
      renderLista();
      renderMapa(mantenerVista);
      marcarActualizado();
    });
  }

  function agregarPatente(patente) {
    patente = normalizar(patente);
    if (!patente) return;
    if (patentes.indexOf(patente) !== -1) {
      mostrarError('Ya estás siguiendo el camión ' + patente + '.');
      return;
    }
    mostrarError('');
    consultar(patente).then(function (camion) {
      if (!camion) {
        mostrarError('No se encontró un camión con la patente ' + patente + '.');
        return;
      }
      patentes.push(patente);
      datos[patente] = camion;
      guardarPatentes();
      input.value = '';
      renderLista();
      renderMapa(false);
    }).catch(function () {
      mostrarError('No se pudo consultar el camión. Intentá nuevamente.');
    });
  }

  function quitarPatente(patente) {
    patentes = patentes.filter(function (p) { return p !== patente; });
    delete datos[patente];
    guardarPatentes();
    renderLista();
    renderMapa(false);
  }

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    agregarPatente(input.value);
  });

  renderLista();
  refrescar(false);
  setInterval(function () {
    if (!document.hidden) refrescar(true);
  }, INTERVALO_MS);
}
