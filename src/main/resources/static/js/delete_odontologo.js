window.addEventListener('load', () => {
  const form = document.querySelector('#delete_odontologo_form');
  const responseBox = document.querySelector('#response');
  const btnListar = document.querySelector('#listar_todos');
  const tabla = document.querySelector('#odontologo_resultado_tabla');
  const tbody = document.querySelector('#odontologo_resultado_body');

  if (!form) {
    console.warn('No se encontró el formulario #delete_odontologo_form');
    return;
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#delete_id')?.value.trim();
    if (!id) {
      mostrarMensaje('Ingresá un ID válido.', true);
      return;
    }

    if (!confirm(`¿Eliminar odontólogo #${id}?`)) return;

    try {
      const res = await fetch(`/odontologo/${encodeURIComponent(id)}`, { method: 'DELETE' });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      form.reset();
      mostrarMensaje(`Odontólogo #${id} eliminado.`, false);
      // Recargar la tabla si está visible
      if (tabla && tabla.style.display !== 'none') {
        await listarTodos();
      }
    } catch (err) {
      mostrarMensaje(`No se pudo eliminar: ${err.message}`, true);
    }
  });

  btnListar?.addEventListener('click', async () => {
    await listarTodos();
  });

  async function listarTodos() {
    ocultarTabla();
    try {
      const res = await fetch('/odontologo');
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      if (!Array.isArray(data) || data.length === 0) {
        mostrarMensaje('No hay odontólogos registrados.', true);
        ocultarTabla();
        return;
      }
      mostrarMensaje(`Se encontraron ${data.length} odontólogos.`, false);
      mostrarTabla(data);
    } catch (err) {
      mostrarMensaje(`Error: ${err.message}`, true);
      ocultarTabla();
    }
  }

  function mostrarTabla(odontologos) {
    if (!tabla || !tbody) return;
    tabla.style.display = 'block';
    tbody.innerHTML = '';
    odontologos.forEach((odontologo) => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${odontologo.id ?? '-'}</td>
        <td>${odontologo.nombre ?? '-'}</td>
        <td>${odontologo.apellido ?? '-'}</td>
        <td>${odontologo.matricula ?? '-'}</td>`;
      tbody.appendChild(tr);
    });
  }

  function ocultarTabla() {
    if (tabla) tabla.style.display = 'none';
    if (tbody) tbody.innerHTML = '';
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.style.display = 'block';
  }
});
