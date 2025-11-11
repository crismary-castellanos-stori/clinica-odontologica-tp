window.addEventListener('load', () => {
  const formId = document.querySelector('#buscar_por_id_form');
  const btnListar = document.querySelector('#listar_todos');
  const resultado = document.querySelector('#resultado_busqueda');
  const tabla = document.querySelector('#turno_resultado_tabla');
  const tbody = document.querySelector('#turno_resultado_body');

  formId?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#buscar_id')?.value.trim();
    if (!id) {
      mostrarResultado('Ingresá un ID válido.', true);
      return;
    }
    await buscarPorId(id);
  });

  btnListar?.addEventListener('click', async () => {
    await listarTodos();
  });

  async function buscarPorId(id) {
    ocultarTabla();
    try {
      const res = await fetch(`/turno/${encodeURIComponent(id)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `HTTP ${res.status}`);
      }
      const turno = await res.json();
      if (!turno) {
        mostrarResultado('No se encontró el turno.', true);
        return;
      }
      mostrarResultado(formatearTurno(turno), false);
    } catch (err) {
      mostrarResultado(`Error: ${err.message}`, true);
    }
  }

  async function listarTodos() {
    try {
      const res = await fetch('/turno');
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      if (!Array.isArray(data) || data.length === 0) {
        mostrarResultado('No hay turnos registrados.', true);
        ocultarTabla();
        return;
      }
      mostrarResultado(`Se encontraron ${data.length} turnos.`, false);
      mostrarTabla(data);
    } catch (err) {
      mostrarResultado(`Error: ${err.message}`, true);
      ocultarTabla();
    }
  }

  function formatearTurno(turno) {
    return (
      `ID: ${turno.id ?? '-'}\n` +
      `Fecha y hora: ${formatearFecha(turno.fecha)}\n` +
      `Odontólogo: ${turno.odontologo?.nombre ?? ''} ${turno.odontologo?.apellido ?? ''} (ID ${turno.odontologo?.id ?? '-'})\n` +
      `Paciente: ${turno.paciente?.nombre ?? ''} ${turno.paciente?.apellido ?? ''} (ID ${turno.paciente?.id ?? '-'})`
    );
  }

  function mostrarTabla(turnos) {
    if (!tabla || !tbody) return;
    tabla.style.display = 'block';
    tbody.innerHTML = '';
    turnos.forEach((turno) => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${turno.id ?? '-'}</td>
        <td>${formatearFecha(turno.fecha)}</td>
        <td>${turno.odontologo?.nombre ?? ''} ${turno.odontologo?.apellido ?? ''} (ID ${turno.odontologo?.id ?? '-'})</td>
        <td>${turno.paciente?.nombre ?? ''} ${turno.paciente?.apellido ?? ''} (ID ${turno.paciente?.id ?? '-'})</td>`;
      tbody.appendChild(tr);
    });
  }

  function ocultarTabla() {
    if (tabla) tabla.style.display = 'none';
    if (tbody) tbody.innerHTML = '';
  }

  function mostrarResultado(texto, esError) {
    if (!resultado) return;
    resultado.textContent = texto;
    resultado.className = `alert ${esError ? 'alert-warning' : 'alert-info'}`;
    resultado.style.whiteSpace = 'pre-wrap';
  }

  function formatearFecha(valor) {
    if (!valor) return '-';
    const date = new Date(valor);
    if (Number.isNaN(date.getTime())) return valor;
    return date.toLocaleString();
  }
});
