window.addEventListener('load', () => {
  const formId = document.querySelector('#buscar_por_id_form');
  const formEmail = document.querySelector('#buscar_por_email_form');
  const resultado = document.querySelector('#resultado_busqueda');

  formId?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#buscar_id')?.value.trim();
    if (!id) {
      mostrarResultado('Ingresá un ID válido.', true);
      return;
    }
    await buscar(`/paciente/${encodeURIComponent(id)}`);
  });

  formEmail?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const email = document.querySelector('#buscar_email')?.value.trim();
    if (!email) {
      mostrarResultado('Ingresá un email válido.', true);
      return;
    }
    await buscar(`/paciente/email/${encodeURIComponent(email)}`);
  });

  async function buscar(url) {
    try {
      const res = await fetch(url);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const paciente = await res.json();
      if (!paciente) {
        mostrarResultado('No se encontró el paciente.', true);
        return;
      }
      mostrarResultado(formatearPaciente(paciente), false);
    } catch (err) {
      mostrarResultado(`Error: ${err.message}`, true);
    }
  }

  function formatearPaciente(p) {
    const domicilio = p.domicilio
      ? `${p.domicilio.calle ?? ''} ${p.domicilio.numero ?? ''} - ${p.domicilio.localidad ?? ''}, ${p.domicilio.provincia ?? ''}`.trim()
      : 'Sin domicilio registrado';

    return (
      `ID: ${p.id ?? '-'}\n` +
      `Nombre: ${p.nombre ?? ''} ${p.apellido ?? ''}\n` +
      `Email: ${p.email ?? ''}\n` +
      `Teléfono: ${p.numeroContacto ?? ''}\n` +
      `Fecha ingreso: ${p.fechaIngreso ?? ''}\n` +
      `Domicilio: ${domicilio}`
    );
  }

  function mostrarResultado(texto, esError) {
    if (!resultado) return;
    resultado.textContent = texto;
    resultado.className = esError ? 'alert alert-warning' : 'alert alert-info';
    resultado.style.whiteSpace = 'pre-wrap';
  }
});
