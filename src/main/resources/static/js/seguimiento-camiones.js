// Seguimiento en vivo de camiones (vistas de donante y entidad).
// Muestra en el mapa los camiones que llevan las donaciones en camino del usuario
// (ítems renderizados por el servidor con data-patente) y los que sigue a mano por patente.
// Cada ubicación tiene un switch para mostrarla u ocultarla en el mapa.
// Reutiliza initDonationMap (mapa.js), igual que la vista de logística del admin.
function initSeguimientoCamiones(config) {
  var INTERVALO_MS = config.intervaloMs || 10000;
  var endpoint = config.endpoint.replace(/\/$/, '');
  var storageKey = config.storageKey;
  var ocultosKey = storageKey + '-ocultos';

  var form = document.getElementById(config.formId);
  var input = document.getElementById(config.inputId);
  var lista = document.getElementById(config.listaId);
  var donacionesEl = document.getElementById(config.donacionesId);
  var errorEl = document.getElementById(config.errorId);
  var actualizadoEl = document.getElementById(config.actualizadoId);

  var itemsDonacion = donacionesEl
    ? Array.prototype.slice.call(donacionesEl.querySelectorAll('[data-patente]'))
    : [];
  var patentesDonaciones = unicas(itemsDonacion.map(function (el) {
    return normalizar(el.getAttribute('data-patente'));
  }));

  var patentes = cargarLista(storageKey).map(normalizar).filter(Boolean); // seguidas a mano
  var ocultos = cargarLista(ocultosKey);
  var datos = {}; // patente -> CamionDTO | null (no encontrado)

  function cargarLista(clave) {
    try {
      var guardadas = JSON.parse(localStorage.getItem(clave) || '[]');
      return Array.isArray(guardadas) ? guardadas : [];
    } catch (e) {
      return [];
    }
  }

  function guardarPatentes() {
    localStorage.setItem(storageKey, JSON.stringify(patentes));
  }

  function guardarOcultos() {
    localStorage.setItem(ocultosKey, JSON.stringify(ocultos));
  }

  function unicas(lista) {
    return lista.filter(function (p, i) { return p && lista.indexOf(p) === i; });
  }

  function normalizar(patente) {
    return (patente || '').replace(/\s+/g, '').toUpperCase();
  }

  function todasLasPatentes() {
    return unicas(patentesDonaciones.concat(patentes));
  }

  function visible(patente) {
    return ocultos.indexOf(patente) === -1;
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

  // Descripciones de las donaciones propias que lleva un camión
  function donacionesDe(patente) {
    return itemsDonacion
      .filter(function (el) { return normalizar(el.getAttribute('data-patente')) === patente; })
      .map(function (el) { return el.getAttribute('data-descripcion'); })
      .filter(Boolean);
  }

  function renderMapa(mantenerVista) {
    var marcadores = todasLasPatentes()
      .filter(visible)
      .map(function (p) { return datos[p]; })
      .filter(tieneUbicacion)
      .map(function (c) {
        var detalle = [];
        var lleva = donacionesDe(normalizar(c.patente));
        if (lleva.length) detalle.push('Lleva: ' + lleva.map(escapar).join(', '));
        if (c.conductor) detalle.push('Conductor: ' + escapar(c.conductor));
        if (!lleva.length && c.descripcionDonacion) detalle.push(escapar(c.descripcionDonacion));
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

  // Configura un switch de visibilidad para la patente según los datos disponibles
  function prepararSwitch(sw, patente) {
    var c = patente ? datos[patente] : null;
    sw.disabled = !tieneUbicacion(c);
    sw.checked = !sw.disabled && visible(patente);
    sw.onchange = function () { cambiarVisibilidad(patente, sw.checked); };
  }

  function crearSwitch(patente) {
    var cont = document.createElement('div');
    cont.className = 'form-check form-switch mb-0';
    cont.title = 'Mostrar en el mapa';
    var sw = document.createElement('input');
    sw.className = 'form-check-input';
    sw.type = 'checkbox';
    sw.setAttribute('role', 'switch');
    sw.setAttribute('aria-label', 'Mostrar ubicación de ' + patente + ' en el mapa');
    prepararSwitch(sw, patente);
    cont.appendChild(sw);
    return cont;
  }

  function textoEstado(c) {
    if (c === undefined) return 'Consultando…';
    if (c === null) return 'No se encontró el camión en logística.';
    var partes = [];
    partes.push('Conductor: ' + (c.conductor || '-'));
    partes.push('ETA: ' + (c.eta || '-'));
    if (!tieneUbicacion(c)) partes.push('Sin ubicación disponible');
    return partes.join(' · ');
  }

  function renderDonaciones() {
    itemsDonacion.forEach(function (el) {
      var patente = normalizar(el.getAttribute('data-patente'));
      var estado = el.querySelector('[data-rol="estado"]');
      if (estado) {
        estado.textContent = patente ? textoEstado(datos[patente]) : 'Todavía no tiene camión asignado.';
      }
      var sw = el.querySelector('input[role="switch"]');
      if (sw) prepararSwitch(sw, patente);
    });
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
      sub.textContent = c === null ? 'No se encontró un camión con esa patente.' : textoEstado(c);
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
      acciones.appendChild(crearSwitch(patente));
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

  function renderTodo(mantenerVista) {
    renderDonaciones();
    renderLista();
    renderMapa(mantenerVista);
  }

  function cambiarVisibilidad(patente, mostrar) {
    ocultos = ocultos.filter(function (p) { return p !== patente; });
    if (!mostrar) ocultos.push(patente);
    guardarOcultos();
    // Re-render para sincronizar los switches de la misma patente en ambas listas
    renderTodo(true);
  }

  function marcarActualizado() {
    if (!actualizadoEl) return;
    actualizadoEl.textContent = 'Actualizado ' + new Date().toLocaleTimeString();
  }

  function refrescar(mantenerVista) {
    var aConsultar = todasLasPatentes();
    if (aConsultar.length === 0) {
      renderTodo(mantenerVista);
      return Promise.resolve();
    }
    return Promise.all(aConsultar.map(function (p) {
      return consultar(p)
        .then(function (camion) { datos[p] = camion; })
        .catch(function () { /* conserva el último dato conocido */ });
    })).then(function () {
      renderTodo(mantenerVista);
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
      renderTodo(false);
    }).catch(function () {
      mostrarError('No se pudo consultar el camión. Intentá nuevamente.');
    });
  }

  function quitarPatente(patente) {
    patentes = patentes.filter(function (p) { return p !== patente; });
    // Si el camión lleva una donación propia sigue en el mapa por esa lista
    if (patentesDonaciones.indexOf(patente) === -1) delete datos[patente];
    guardarPatentes();
    renderTodo(false);
  }

  form.addEventListener('submit', function (e) {
    e.preventDefault();
    agregarPatente(input.value);
  });

  renderDonaciones();
  renderLista();
  refrescar(false);
  setInterval(function () {
    if (!document.hidden) refrescar(true);
  }, INTERVALO_MS);
}
