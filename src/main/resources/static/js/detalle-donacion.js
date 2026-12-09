/*
 * Modal compartido de detalle de donación
 *
 * Los datos llegan como JSON en el atributo data-detalle del elemento que abre el modal:
 * {
 *   titulo, descripcion, categoria, subcategoria, estado, estadoClase, fechaRegistro, registradoPor,   // titulo ya incluye subcategoria y vencimiento; registradoPor puede ser null
 *   donante,                                    // se omite en vistas públicas
 *   bienes:    [{ descripcion, cantidad, detalle, foto }],   // foto: URL | null
 *   historial: [{ estado, fecha, observacion }],
 *   recepcion: { fecha, fotos: [{ url, descripcion }] } | null,
 *   entidad:   { nombre, ubicacion } | null
 * }
 */
(function () {
  var modal = document.getElementById('modalDetalleDonacion');
  if (!modal) {
    return;
  }

  function $(id) {
    return document.getElementById(id);
  }

  function crear(tag, className, texto) {
    var nodo = document.createElement(tag);
    if (className) nodo.className = className;
    if (texto != null) nodo.textContent = texto;
    return nodo;
  }

  function mostrar(nodo, visible) {
    nodo.classList.toggle('d-none', !visible);
  }

  // Render del detalle

  function renderBienes(bienes) {
    var tbody = $('detalleBienes');
    tbody.replaceChildren();
    bienes.forEach(function (bien) {
      var fila = crear('tr');
      fila.append(
        crear('td', null, bien.descripcion),
        crear('td', null, bien.cantidad),
        crear('td', 'text-muted small', bien.detalle || '—')
      );
      tbody.append(fila);
    });
  }

  function renderGaleria(contenedor, fotos) {
    contenedor.replaceChildren();
    fotos.forEach(function (foto, indice) {
      var boton = crear('button', 'dt-galeria-item');
      boton.type = 'button';
      boton.setAttribute('aria-label', 'Ver foto en grande: ' + foto.descripcion);

      var img = crear('img');
      img.src = foto.url;
      img.alt = foto.descripcion;
      img.loading = 'lazy';

      var figura = crear('figure', 'mb-0');
      figura.append(img, crear('figcaption', null, foto.descripcion));
      boton.append(figura);

      boton.addEventListener('click', function () {
        abrirVisor(fotos, indice, boton);
      });
      contenedor.append(boton);
    });
  }

  function renderHistorial(historial) {
    var lista = $('detalleHistorial');
    lista.replaceChildren();
    historial.forEach(function (paso) {
      var item = crear('div', 'list-group-item px-0');
      var fila = crear('div', 'd-flex justify-content-between align-items-center');
      var estado = crear('span');
      estado.append(crear('i', 'bi bi-check-circle-fill text-success me-2'), document.createTextNode(paso.estado));
      fila.append(estado, crear('span', 'text-muted small', paso.fecha));
      item.append(fila);
      if (paso.observacion) {
        item.append(crear('p', 'small text-muted mb-0 mt-1', paso.observacion));
      }
      lista.append(item);
    });
  }

  function renderDetalle(d) {
    $('detalleTitulo').textContent = d.titulo;
    $('detalleCategoria').textContent = d.categoria;

    var estado = $('detalleEstado');
    estado.textContent = d.estado;
    estado.className = 'dt-badge dt-badge-' + d.estadoClase;

    $('detalleDescripcion').textContent = d.descripcion;
    $('detalleFechaRegistro').textContent = d.fechaRegistro;
    if ($('detalleRegistradoPor')) {
      $('detalleRegistradoPor').textContent = d.registradoPor ? ' por ' + d.registradoPor : '';
    }
    if ($('detalleDonante')) {
      $('detalleDonante').textContent = d.donante || '—';
    }

    renderBienes(d.bienes);

    // Fotos de la donación: las de los bienes que tengan foto, con la descripción del bien
    var fotosBienes = d.bienes
      .filter(function (bien) { return bien.foto; })
      .map(function (bien) { return { url: bien.foto, descripcion: bien.descripcion }; });
    renderGaleria($('detalleFotosBienes'), fotosBienes);
    mostrar($('detalleFotosBienes'), fotosBienes.length > 0);
    mostrar($('detalleSinFotosBienes'), fotosBienes.length === 0);

    renderHistorial(d.historial);

    // Confirmación de recepción: solo existe si la entidad confirmó la entrega
    var recepcion = d.recepcion;
    mostrar($('detalleRecepcion'), !!recepcion);
    mostrar($('detalleSinRecepcion'), !recepcion);
    // Una donación entregada sí fue recibida, pueden existir sin confirmacion de entrega
    $('detalleSinRecepcionTexto').textContent = d.estadoClase === 'entregada'
      ? 'Sin fotos de recepción cargadas.'
      : 'Todavía no confirmada por la entidad beneficiaria.';
    if (recepcion) {
      $('detalleFechaRecepcion').textContent = recepcion.fecha;
      renderGaleria($('detalleFotosRecepcion'), recepcion.fotos);
    }

    $('detalleEntidad').textContent = d.entidad
      ? d.entidad.nombre + ' — ' + d.entidad.ubicacion
      : 'Todavía sin asignar.';
  }

  modal.addEventListener('show.bs.modal', function (event) {
    var origen = event.relatedTarget;
    if (origen && origen.dataset.detalle) {
      renderDetalle(JSON.parse(origen.dataset.detalle));
    }
  });

  // Para abrir el detalle-donacion desde componente que no es un elemento con data-bs-toggle (ej. un marcador del mapa)
  window.abrirDetalleDonacion = function (detalle) {
    renderDetalle(detalle);
    bootstrap.Modal.getOrCreateInstance(modal).show();
  };

  // Filas de tabla (.dt-fila-clickable)
  var filaOrigen = null;

  document.addEventListener('click', function (event) {
    var fila = event.target.closest && event.target.closest('.dt-fila-clickable[data-detalle]');
    if (fila) {
      filaOrigen = fila;
      renderDetalle(JSON.parse(fila.dataset.detalle));
      bootstrap.Modal.getOrCreateInstance(modal).show(fila);
    }
  });

  // Al cerrar, el foco vuelve a la fila
  modal.addEventListener('hidden.bs.modal', function () {
    if (filaOrigen) {
      filaOrigen.focus();
      filaOrigen = null;
    }
  });

  // Visor de foto en grande

  var visor = $('dtVisorFotos');
  var visorFotos = [];
  var visorIndice = 0;
  var visorOrigen = null;

  function mostrarFotoVisor() {
    var foto = visorFotos[visorIndice];
    $('dtVisorImagen').src = foto.url;
    $('dtVisorImagen').alt = foto.descripcion;
    $('dtVisorDescripcion').textContent = foto.descripcion + ' (' + (visorIndice + 1) + ' de ' + visorFotos.length + ')';
    var variasFotos = visorFotos.length > 1;
    $('dtVisorAnterior').classList.toggle('invisible', !variasFotos);
    $('dtVisorSiguiente').classList.toggle('invisible', !variasFotos);
  }

  function abrirVisor(fotos, indice, origen) {
    visorFotos = fotos;
    visorIndice = indice;
    visorOrigen = origen;
    mostrarFotoVisor();
    visor.hidden = false;
    visor.querySelector('.dt-visor-cerrar').focus();
  }

  function cerrarVisor() {
    if (visor.hidden) return;
    visor.hidden = true;
    // Sin esto el foco queda en un botón oculto y el Esc siguiente ya no cierra el modal
    if (visorOrigen) {
      visorOrigen.focus();
    }
    visorOrigen = null;
  }

  function moverVisor(paso) {
    visorIndice = (visorIndice + paso + visorFotos.length) % visorFotos.length;
    mostrarFotoVisor();
  }

  visor.querySelector('.dt-visor-cerrar').addEventListener('click', cerrarVisor);
  $('dtVisorAnterior').addEventListener('click', function () { moverVisor(-1); });
  $('dtVisorSiguiente').addEventListener('click', function () { moverVisor(1); });

  // Clic en el fondo oscuro (fuera de la foto y los botones) cierra el visor
  visor.addEventListener('click', function (event) {
    if (event.target === visor) cerrarVisor();
  });

  visor.addEventListener('keydown', function (event) {
    if (event.key === 'Escape') {
      event.stopPropagation(); // Esc cierra solo el visor y no el modal
      cerrarVisor();
    } else if (event.key === 'ArrowLeft') {
      moverVisor(-1);
    } else if (event.key === 'ArrowRight') {
      moverVisor(1);
    }
  });

  modal.addEventListener('hidden.bs.modal', cerrarVisor);

  // Cards y filas de tabla clickeables

  document.addEventListener('keydown', function (event) {
    var origen = event.target;
    if (origen.matches && origen.matches('.dt-donation-card--clickable, .dt-donation-trigger, .dt-fila-clickable') && (event.key === 'Enter' || event.key === ' ')) {
      event.preventDefault();
      origen.click();
    }
  });
})();
