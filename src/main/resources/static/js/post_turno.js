window.addEventListener('load', () => {
  const form = document.querySelector('#add_new_turno');
  const responseBox = document.querySelector('#response');

  if (!form) {
    console.warn('No se encontró el formulario #add_new_turno');
    return;
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();

    const payload = construirPayload();
    if (!payload) {
      mostrarMensaje('Completá los campos obligatorios.', true);
      return;
    }

    try {
      const res = await fetch('/turno', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      form.reset();
      mostrarMensaje('Turno guardado correctamente.', false);
    } catch (err) {
      mostrarMensaje(`No se pudo guardar el turno: ${err.message}`, true);
    }
  });

  function construirPayload() {
    const fecha = document.querySelector('#fecha')?.value;
    const odontologoId = document.querySelector('#odontologo_id')?.value;
    const pacienteId = document.querySelector('#paciente_id')?.value;

    if (!fecha || !odontologoId || !pacienteId) return null;

    return {
      fecha,
      odontologo: { id: Number(odontologoId) },
      paciente: { id: Number(pacienteId) },
    };
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.style.display = 'block';
  }
});
