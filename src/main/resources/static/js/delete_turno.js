window.addEventListener('load', () => {
  const form = document.querySelector('#delete_turno_form');
  const responseBox = document.querySelector('#response');
  const btnListar = document.querySelector('#listar_todos');
  const tabla = document.querySelector('#turno_resultado_tabla');
  const tbody = document.querySelector('#turno_resultado_body');

  if (!form) {
    console.warn('No se encontró el formulario #delete_turno_form');
    return;
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#delete_id')?.value.trim();
    if (!id) {
      mostrarMensaje('Ingresá un ID válido.', true);
      return;
    }

    if (!confirm(`¿Eliminar turno #${id}?`)) return;

    try {
      const res = await fetch(`/turno/${encodeURIComponent(id)}`, { method: 'DELETE' });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `HTTP ${res.status}`);
      }
      form.reset();
      mostrarMensaje(`Turno #${id} eliminado.`, false);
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
      const res = await fetch('/turno');
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      if (!Array.isArray(data) || data.length === 0) {
        mostrarMensaje('No hay turnos registrados.', true);
        ocultarTabla();
        return;
      }
      mostrarMensaje(`Se encontraron ${data.length} turnos.`, false);
      mostrarTabla(data);
    } catch (err) {
      mostrarMensaje(`Error: ${err.message}`, true);
      ocultarTabla();
    }
  }

  function mostrarTabla(turnos) {
    if (!tabla || !tbody) return;
    tabla.style.display = 'block';
    tbody.innerHTML = '';
    turnos.forEach((turno) => {
      const tr = document.createElement('tr');
      const fecha = formatearFecha(turno.fecha);
      const odontologo = `${turno.odontologo?.nombre ?? ''} ${turno.odontologo?.apellido ?? ''}`.trim() || '-';
      const paciente = `${turno.paciente?.nombre ?? ''} ${turno.paciente?.apellido ?? ''}`.trim() || '-';
      tr.innerHTML = `
        <td>${turno.id ?? '-'}</td>
        <td>${fecha}</td>
        <td>${odontologo}</td>
        <td>${paciente}</td>`;
      tbody.appendChild(tr);
    });
  }

  function ocultarTabla() {
    if (tabla) tabla.style.display = 'none';
    if (tbody) tbody.innerHTML = '';
  }

  function formatearFecha(valor) {
    if (!valor) return '-';
    const date = new Date(valor);
    if (Number.isNaN(date.getTime())) return valor;
    return date.toLocaleString();
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.style.display = 'block';
  }
});
