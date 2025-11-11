window.addEventListener('load', () => {
  const form = document.querySelector('#delete_paciente_form');
  const responseBox = document.querySelector('#response');

  if (!form) {
    console.warn('No se encontró el formulario #delete_paciente_form');
    return;
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#delete_id')?.value.trim();
    if (!id) {
      mostrarMensaje('Ingresá un ID válido.', true);
      return;
    }

    if (!confirm(`¿Eliminar paciente #${id}?`)) {
      return;
    }

    try {
      const res = await fetch(`/paciente/${encodeURIComponent(id)}`, { method: 'DELETE' });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      form.reset();
      mostrarMensaje(`Paciente #${id} eliminado.`, false);
    } catch (err) {
      mostrarMensaje(`No se pudo eliminar: ${err.message}`, true);
    }
  });

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.style.display = 'block';
  }
});
