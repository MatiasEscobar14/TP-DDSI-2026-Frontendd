(() => {
  const modal = document.getElementById('modalCamion');
  modal.addEventListener('show.bs.modal', event => {
    const button = event.relatedTarget;
    if (!button) return;
    const form = modal.querySelector('form');
    const values = button.dataset;
    form.elements.id.value = values.editarCamion || '';
    for (const [field, key] of Object.entries({codigo:'codigo', patente:'patente', capacidadCarga:'carga', capacidadVolumen:'volumen', altura:'altura'})) {
      form.elements[field].value = values[key] || '';
    }
    document.getElementById('tituloCamion').textContent = values.editarCamion ? 'Modificar camión' : 'Agregar camión';
  });
  if (modal.dataset.reabrir === 'true') {
    window.addEventListener('DOMContentLoaded', () => bootstrap.Modal.getOrCreateInstance(modal).show());
  }
  const plan = document.getElementById('planificar');
  const selection = [...document.querySelectorAll('input[form="planificar"][type="checkbox"]')];
  function updateMode() {
    const general = plan.elements.modo.value === 'GENERAL';
    selection.forEach(input => { input.disabled = general || input.dataset.permitida !== 'true' || plan.dataset.bloqueado === 'true'; });
  }
  plan.addEventListener('change', updateMode);
  updateMode();
  document.querySelectorAll('#camiones form, #modalCamion form, #planificacion form[method="post"]').forEach(form => {
    if (form.classList.contains('consulta-optimizador')) return;
    form.addEventListener('submit', event => {
      if (form.dataset.enviando === 'true') { event.preventDefault(); return; }
      if (form === plan) {
        const general = plan.elements.modo.value === 'GENERAL';
        if (!general && (!selection.some(i => i.name === 'donacionIds' && i.checked && !i.disabled) || !selection.some(i => i.name === 'camionIds' && i.checked && !i.disabled))) {
          event.preventDefault(); const error = document.getElementById('errorSeleccion');
          error.textContent = 'Seleccioná al menos una donación elegible y un camión disponible.'; error.hidden = false; return;
        }
        if (general && !window.confirm('¿Ejecutar planificación general? Se considerará el alcance definido por el backend, sin usar la selección manual.')) { event.preventDefault(); return; }
      }
      if (form.dataset.confirmar && !window.confirm(form.dataset.confirmar)) { event.preventDefault(); return; }
      form.dataset.enviando = 'true';
      form.querySelectorAll('button[type="submit"]').forEach(button => { button.disabled = true; button.textContent = 'Enviando…'; });
    });
  });
  const consulta = document.getElementById('consultaPlanificacion');
  if (!consulta) return;
  const target = document.getElementById('resultadoPlanificacion');
  const status = document.getElementById('estadoConsulta');
  const retry = document.getElementById('reintentarConsulta');
  let running = false;
  let consultaManual = false;
  // Delegación: los formularios también aparecen en los fragmentos renovados por polling.
  consulta.addEventListener('submit', event => {
    if (!event.target.matches('form.consulta-optimizador')) return;
    if (consultaManual) { event.preventDefault(); return; }
    consultaManual = true;
    consulta.querySelectorAll('.consulta-optimizador button').forEach(button => { button.disabled = true; });
    retry.disabled = true;
    status.textContent = 'Consultando resultado al optimizador…';
  });
  function completed() { return target.querySelector('[data-planificacion-resultado]')?.dataset.finalizada === 'true'; }
  async function poll() {
    if (running || consultaManual) return;
    if (completed()) { status.textContent = 'Consulta finalizada. Actualizá el panel para ver los cambios en flota y donaciones.'; return; }
    running = true; retry.hidden = true; status.textContent = 'Consultando estado de planificación…';
    const controller = new AbortController(); const timeout = setTimeout(() => controller.abort(), 18000);
    try {
      const response = await fetch(consulta.dataset.url, {headers: {'Accept':'text/html'}, credentials:'same-origin', cache:'no-store', signal:controller.signal});
      if (response.redirected) throw new Error('La sesión requiere atención. Recargá la página para iniciar sesión.');
      if (!response.ok) throw new Error(response.status === 403 ? 'No tenés permiso para consultar esta ejecución.' : 'No se pudo consultar la ejecución. Podés reintentar la consulta sin volver a ejecutarla.');
      const documentResult = new DOMParser().parseFromString(await response.text(), 'text/html');
      const result = documentResult.querySelector('[data-planificacion-resultado]');
      if (!result) throw new Error('La respuesta no contiene un resultado de planificación válido.');
      if (consultaManual) return;
      target.replaceChildren(document.importNode(result, true));
      if (completed()) status.textContent = 'Consulta finalizada. Actualizá el panel para ver la flota y las donaciones actualizadas.';
      else { status.textContent = 'Procesamiento en curso. Próxima consulta en 5 segundos.'; setTimeout(poll, 5000); }
    } catch (error) {
      if (consultaManual) return;
      status.textContent = error.name === 'AbortError' ? 'La consulta demoró demasiado. Podés reintentar sin reenviar la planificación.' : (error instanceof TypeError ? 'No se pudo conectar. Reintentá la consulta cuando se restablezca la conexión.' : error.message);
      retry.hidden = false;
    } finally { clearTimeout(timeout); running = false; }
  }
  retry.addEventListener('click', poll);
  poll();
})();
