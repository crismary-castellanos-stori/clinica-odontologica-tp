window.addEventListener('load', () => {
  const form = document.querySelector('#add_new_odontologo');
  const responseBox = document.querySelector('#response');

  if (!form) {
    console.warn('No se encontró el formulario #add_new_odontologo');
    return;
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();

    const payload = {
      nombre: document.querySelector('#nombre')?.value.trim() || '',
      apellido: document.querySelector('#apellido')?.value.trim() || '',
      matricula: document.querySelector('#matricula')?.value.trim() || '',
    };

    try {
      const res = await fetch('/odontologo', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }

      form.reset();
      document.querySelector('#nombre')?.focus();
      mostrarMensaje('Odontólogo guardado correctamente.', false);
    } catch (err) {
      mostrarMensaje(`No se pudo guardar el odontólogo: ${err.message}`, true);
    }
  });

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.style.display = 'block';
  }
});
