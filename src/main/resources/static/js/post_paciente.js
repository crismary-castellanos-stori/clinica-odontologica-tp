const responseBoxId = 'response';

window.addEventListener('load', () => {
  const form = document.querySelector('#add_new_paciente');
  const responseBox = document.getElementById(responseBoxId);

  if (!form) {
    console.warn('No se encontró el formulario #add_new_paciente');
    return;
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();

    const payload = buildPayload();

    try {
      const res = await fetch('/paciente', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }

      limpiarFormulario(form);
      mostrarMensaje('Paciente guardado correctamente.', false);
    } catch (err) {
      mostrarMensaje(`No se pudo guardar el paciente: ${err.message}`, true);
    }
  });

  function buildPayload() {
    const numeroContacto = document.querySelector('#numeroContacto')?.value.trim();
    const domicilioNumero = document.querySelector('#domicilio_numero')?.value.trim();

    return {
      nombre: document.querySelector('#nombre')?.value.trim() || '',
      apellido: document.querySelector('#apellido')?.value.trim() || '',
      email: document.querySelector('#email')?.value.trim() || '',
      numeroContacto: numeroContacto ? Number(numeroContacto) : null,
      fechaIngreso: document.querySelector('#fechaIngreso')?.value || null,
      domicilio: {
        calle: document.querySelector('#domicilio_calle')?.value.trim() || '',
        numero: domicilioNumero ? Number(domicilioNumero) : null,
        localidad: document.querySelector('#domicilio_localidad')?.value.trim() || '',
        provincia: document.querySelector('#domicilio_provincia')?.value.trim() || '',
      },
    };
  }

  function limpiarFormulario(form) {
    form.reset();
    document.querySelector('#nombre')?.focus();
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = esError ? 'alert alert-danger' : 'alert alert-success';
    responseBox.style.display = 'block';
  }
});
