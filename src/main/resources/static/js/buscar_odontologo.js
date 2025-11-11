window.addEventListener('load', () => {
  const formId = document.querySelector('#buscar_por_id_form');
  const formMatricula = document.querySelector('#buscar_por_matricula_form');
  const resultado = document.querySelector('#resultado_busqueda');

  formId?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#buscar_id')?.value.trim();
    if (!id) {
      mostrarResultado('Ingresá un ID válido.', true);
      return;
    }
    await buscar(`/odontologo/${encodeURIComponent(id)}`);
  });

  formMatricula?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const matricula = document.querySelector('#buscar_matricula')?.value.trim();
    if (!matricula) {
      mostrarResultado('Ingresá una matrícula válida.', true);
      return;
    }
    await buscar(`/odontologo/matricula/${encodeURIComponent(matricula)}`);
  });

  async function buscar(url) {
    try {
      const res = await fetch(url);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const data = await res.json();
      if (!data) {
        mostrarResultado('No se encontró el odontólogo.', true);
        return;
      }
      mostrarResultado(formatearOdontologo(data), false);
    } catch (err) {
      mostrarResultado(`Error: ${err.message}`, true);
    }
  }

  function formatearOdontologo(o) {
    return (
      `ID: ${o.id ?? '-'}\n` +
      `Nombre: ${o.nombre ?? ''} ${o.apellido ?? ''}\n` +
      `Matrícula: ${o.matricula ?? ''}`
    );
  }

  function mostrarResultado(texto, esError) {
    if (!resultado) return;
    resultado.textContent = texto;
    resultado.className = `alert ${esError ? 'alert-warning' : 'alert-info'}`;
    resultado.style.whiteSpace = 'pre-wrap';
  }
});
