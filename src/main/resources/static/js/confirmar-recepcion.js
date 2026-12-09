(function () {
  var MB = 1024 * 1024;
  var MAX_POR_FOTO = 5 * MB;
  var MAX_TOTAL = 10 * MB;

  var modal = document.getElementById('modalConfirmarRecepcion');
  if (!modal) {
    return;
  }

  var form = modal.querySelector('form');
  var titulo = modal.querySelector('[data-recepcion-titulo]');
  var fotos = modal.querySelector('input[type="file"]');
  var error = modal.querySelector('[data-recepcion-error]');

  function validarTamanio() {
    var archivos = Array.prototype.slice.call(fotos.files);
    var total = archivos.reduce(function (suma, foto) { return suma + foto.size; }, 0);
    var mensaje = '';
    if (archivos.some(function (foto) { return foto.size > MAX_POR_FOTO; })) {
      mensaje = 'Cada foto puede pesar hasta 5 MB.';
    } else if (total > MAX_TOTAL) {
      mensaje = 'Entre todas las fotos pueden pesar hasta 10 MB.';
    }
    fotos.setCustomValidity(mensaje);
    fotos.classList.toggle('is-invalid', mensaje !== '');
    error.textContent = mensaje;
  }

  modal.addEventListener('show.bs.modal', function (event) {
    var boton = event.relatedTarget;
    if (!boton) {
      return;
    }
    form.action = boton.dataset.accion;
    titulo.textContent = boton.dataset.titulo || '';
    fotos.value = '';
    validarTamanio();
  });

  fotos.addEventListener('change', validarTamanio);

  // Evita el doble envío mientras se suben las fotos
  form.addEventListener('submit', function () {
    form.querySelector('button[type="submit"]').disabled = true;
  });
})();
