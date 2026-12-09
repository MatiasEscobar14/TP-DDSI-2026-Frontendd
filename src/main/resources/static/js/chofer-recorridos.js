(() => {
  let enviando = false;
  document.querySelectorAll('.inicio-recorrido').forEach(form => {
    form.addEventListener('submit', event => {
      if (enviando || !window.confirm('¿Iniciar este recorrido?')) { event.preventDefault(); return; }
      enviando = true;
      document.querySelectorAll('.inicio-recorrido button').forEach(button => { button.disabled = true; });
      document.getElementById('estadoInicio').textContent = 'Solicitando el inicio del recorrido…';
    });
  });
})();
