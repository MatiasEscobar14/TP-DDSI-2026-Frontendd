(function () {

  // Registro de donación

  var form = document.getElementById('formRegistroDonacion');
  if (form) {
    var subcategorias = JSON.parse(form.dataset.subcategorias || '[]');
    var lista = form.querySelector('[data-lista-bienes]');
    var plantilla = document.getElementById('plantillaBien');

    // Un bloque oculto también se deshabilita: así no se envía ni bloquea el submit por "required"
    var mostrarBloque = function (bloque, visible) {
      bloque.hidden = !visible;
      bloque.querySelectorAll('input, select').forEach(function (campo) {
        campo.disabled = !visible;
      });
    };

    var cargarSubcategorias = function (select, categoriaId, valor) {
      var opciones = subcategorias.filter(function (sub) {
        return String(sub.categoriaId) === categoriaId;
      });
      var vacia = new Option(categoriaId ? 'Seleccioná una subcategoría' : 'Primero elegí una categoría', '');
      select.replaceChildren(vacia);
      opciones.forEach(function (sub) {
        select.append(new Option(sub.nombre, sub.id, false, String(sub.id) === String(valor)));
      });
      select.disabled = opciones.length === 0;
    };

    var actualizarCategoria = function (bien, valorSubcategoria) {
      var categoria = bien.querySelector('[data-categoria]');
      var opcion = categoria.selectedOptions[0];
      cargarSubcategorias(bien.querySelector('[data-subcategoria]'), categoria.value, valorSubcategoria);
      mostrarBloque(bien.querySelector('[data-solo="estado"]'), opcion.dataset.requiereEstado === 'true');
      mostrarBloque(bien.querySelector('[data-solo="vencimiento"]'), opcion.dataset.perecedera === 'true');
    };

    var renumerar = function () {
      var bienes = lista.querySelectorAll('[data-bien]');
      bienes.forEach(function (bien, indice) {
        bien.querySelector('[data-bien-numero]').textContent = indice + 1;
        var quitar = bien.querySelector('[data-quitar-bien]');
        quitar.setAttribute('aria-label', 'Quitar bien ' + (indice + 1));
        quitar.disabled = bienes.length === 1;
        bien.querySelectorAll('[name], [id], [for], [aria-labelledby], [aria-describedby]').forEach(function (nodo) {
          ['name', 'id', 'for', 'aria-labelledby', 'aria-describedby'].forEach(function (atributo) {
            var valor = nodo.getAttribute(atributo);
            if (valor) {
              nodo.setAttribute(atributo, valor
                .replace(/bienes\[\d+\]/, 'bienes[' + indice + ']')
                .replace(/bien-\d+-/, 'bien-' + indice + '-'));
            }
          });
        });
      });
      form.querySelectorAll('[data-cantidad-bienes]').forEach(function (nodo) {
        nodo.textContent = bienes.length;
      });
      form.querySelector('[data-texto-bienes]').textContent = bienes.length === 1 ? 'bien' : 'bienes';
    };

    var configurarBien = function (bien) {
      var subcategoria = bien.querySelector('[data-subcategoria]');
      actualizarCategoria(bien, subcategoria.dataset.valor);

      bien.querySelector('[data-categoria]').addEventListener('change', function () {
        actualizarCategoria(bien, null);
      });

      var foto = bien.querySelector('[data-foto]');
      var preview = bien.querySelector('[data-foto-preview]');
      foto.addEventListener('change', function () {
        if (preview.src) URL.revokeObjectURL(preview.src);
        var archivo = foto.files[0];
        preview.hidden = !archivo;
        if (archivo) preview.src = URL.createObjectURL(archivo);
      });

      bien.querySelector('[data-quitar-bien]').addEventListener('click', function () {
        var anterior = bien.previousElementSibling || bien.nextElementSibling;
        bien.remove();
        renumerar();
        // El foco no se pierde al quitar la tarjeta en la que estaba
        (anterior ? anterior.querySelector('[data-categoria]') : form.querySelector('[data-agregar-bien]')).focus();
      });
    };

    lista.querySelectorAll('[data-bien]').forEach(configurarBien);
    renumerar();

    form.querySelector('[data-agregar-bien]').addEventListener('click', function () {
      var bien = plantilla.content.firstElementChild.cloneNode(true);
      lista.append(bien);
      configurarBien(bien);
      renumerar();
      bien.querySelector('[data-categoria]').focus();
    });
  }

  // Marcar como vencida

  var modalVencida = document.getElementById('modalVencida');
  if (modalVencida) {
    document.querySelectorAll('[data-marcar-vencida]').forEach(function (boton) {
      boton.addEventListener('click', function (event) {
        // La fila abre el detalle: el botón solo abre la confirmación
        event.stopPropagation();
        var formVencida = modalVencida.querySelector('form');
        formVencida.action = boton.dataset.url;
        formVencida.reset();
        modalVencida.querySelector('[data-vencida-titulo]').textContent = boton.dataset.titulo;
        bootstrap.Modal.getOrCreateInstance(modalVencida).show(boton);
      });
    });
  }

  // Envío de formularios

  document.querySelectorAll('form[data-dt-enviando]').forEach(function (formulario) {
    formulario.addEventListener('submit', function () {
      var boton = formulario.querySelector('button[type="submit"]');
      boton.disabled = true;
      boton.querySelector('[data-spinner]').classList.remove('d-none');
    });
  });

  // Si al volver atrás el navegador restaura la página desde caché, los botones quedarían deshabilitados
  window.addEventListener('pageshow', function (event) {
    if (!event.persisted) return;
    document.querySelectorAll('form[data-dt-enviando] button[type="submit"]').forEach(function (boton) {
      boton.disabled = false;
      boton.querySelector('[data-spinner]').classList.add('d-none');
    });
  });

  // Error devuelto por el back: se lleva la vista hasta el mensaje
  var error = document.querySelector('[data-enfocar]');
  if (error) {
    error.scrollIntoView({ block: 'center' });
  }
})();
