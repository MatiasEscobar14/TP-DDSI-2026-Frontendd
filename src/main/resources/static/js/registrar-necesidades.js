/*
 * /entidad/registrar-necesidades:
 *  - la subcategoría se elige después de la categoría (mismo criterio que el registro de donaciones del admin);
 *  - la frecuencia solo aplica a las necesidades recurrentes: se muestra (y es obligatoria) cuando el tipo es
 *    RECURRENTE; para el resto se oculta y se vacía.
 */
(function () {
  var form = document.getElementById('formNecesidad');
  if (!form) {
    return;
  }

  // Subcategorías según la categoría
  var subcategorias = JSON.parse(form.dataset.subcategorias || '[]');
  var categoria = form.querySelector('[data-categoria]');
  var subcategoria = form.querySelector('[data-subcategoria]');

  var cargarSubcategorias = function (valor) {
    var opciones = subcategorias.filter(function (sub) {
      return String(sub.categoriaId) === categoria.value;
    });
    var vacia = new Option(categoria.value ? 'Seleccioná una subcategoría' : 'Primero elegí una categoría', '');
    subcategoria.replaceChildren(vacia);
    opciones.forEach(function (sub) {
      subcategoria.append(new Option(sub.nombre, sub.id, false, String(sub.id) === String(valor)));
    });
    subcategoria.disabled = opciones.length === 0;
  };

  categoria.addEventListener('change', function () {
    cargarSubcategorias(null);
  });
  // Al volver a mostrar el formulario tras un error se conserva la subcategoría elegida
  cargarSubcategorias(subcategoria.dataset.valor);

  // Frecuencia solo para recurrentes
  var tipo = form.querySelector('[data-tipo-necesidad]');
  var campo = form.querySelector('[data-campo-frecuencia]');
  var frecuencia = campo.querySelector('input');

  var actualizarFrecuencia = function () {
    var recurrente = tipo.value === 'RECURRENTE';
    campo.hidden = !recurrente;
    frecuencia.required = recurrente;
    if (!recurrente) {
      frecuencia.value = '';
    }
  };

  tipo.addEventListener('change', actualizarFrecuencia);
  actualizarFrecuencia();
})();
