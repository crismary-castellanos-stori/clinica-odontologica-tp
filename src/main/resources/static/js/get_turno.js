const tbody = document.getElementById('turnoTableBody');
const editPanel = document.getElementById('div_turno_updating');
const form = document.getElementById('update_turno_form');
const cancelBtn = document.getElementById('cancel_edit');
const responseBox = document.getElementById('response');

const inputId = document.getElementById('turno_id');
const inputFecha = document.getElementById('turno_fecha');
const inputOdontologo = document.getElementById('turno_odontologo');
const inputPaciente = document.getElementById('turno_paciente');

let turnoActual = null;

document.addEventListener('DOMContentLoaded', () => {
  cargarTurnos();

  tbody?.addEventListener('click', manejarAcciones);
  form?.addEventListener('submit', actualizarTurno);
  cancelBtn?.addEventListener('click', () => {
    ocultarPanel();
    form?.reset();
  });
});

async function cargarTurnos() {
  if (!tbody) return;
  tbody.innerHTML = `<tr><td colspan="5">Cargando...</td></tr>`;
  try {
    const res = await fetch('/turno');
    if (!res.ok) throw new Error(`Error HTTP ${res.status}`);
    const data = await res.json();

    if (!Array.isArray(data) || data.length === 0) {
      tbody.innerHTML = `<tr><td colspan="5" class="text-muted">Sin turnos registrados</td></tr>`;
      return;
    }

    tbody.innerHTML = '';
    data.forEach((turno) => {
      const tr = document.createElement('tr');
      tr.id = `tr_${turno.id}`;

      const fecha = formatearFecha(turno.fecha);
      const odontologo = `${turno.odontologo?.nombre ?? ''} ${turno.odontologo?.apellido ?? ''}`.trim();
      const paciente = `${turno.paciente?.nombre ?? ''} ${turno.paciente?.apellido ?? ''}`.trim();

      tr.innerHTML = `
        <td>
          <button class="btn btn-sm btn-info" data-action="edit" data-id="${turno.id}">${turno.id}</button>
        </td>
        <td>${fecha}</td>
        <td>${odontologo || '-'}</td>
        <td>${paciente || '-'}</td>
        <td>
          <button class="btn btn-sm btn-primary me-2" data-action="edit" data-id="${turno.id}">Editar</button>
          <button class="btn btn-sm btn-danger" data-action="delete" data-id="${turno.id}">Eliminar</button>
        </td>`;
      tbody.appendChild(tr);
    });
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="5" class="text-danger">Error: ${err.message}</td></tr>`;
  }
}

async function manejarAcciones(event) {
  const btn = event.target.closest('button[data-action]');
  if (!btn) return;
  const id = btn.dataset.id;
  if (!id) return;

  if (btn.dataset.action === 'edit') {
    await cargarTurnoEnFormulario(id);
  } else if (btn.dataset.action === 'delete') {
    await eliminarTurno(id);
  }
}

async function cargarTurnoEnFormulario(id) {
  try {
    const res = await fetch(`/turno/${encodeURIComponent(id)}`);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    turnoActual = await res.json();

    if (inputId) inputId.value = turnoActual.id ?? '';
    if (inputFecha) inputFecha.value = normalizarFecha(turnoActual.fecha);
    if (inputOdontologo) inputOdontologo.value = turnoActual.odontologo?.id ?? '';
    if (inputPaciente) inputPaciente.value = turnoActual.paciente?.id ?? '';

    mostrarPanel();
  } catch (err) {
    mostrarMensaje(`Error al obtener turno: ${err.message}`, true);
  }
}

async function eliminarTurno(id) {
  if (!confirm(`¿Eliminar turno #${id}?`)) return;
  try {
    const res = await fetch(`/turno/${encodeURIComponent(id)}`, { method: 'DELETE' });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    document.getElementById(`tr_${id}`)?.remove();
    mostrarMensaje(`Turno #${id} eliminado.`, false);
  } catch (err) {
    mostrarMensaje(`No se pudo eliminar: ${err.message}`, true);
  }
}

async function actualizarTurno(event) {
  event.preventDefault();
  if (!turnoActual) {
    mostrarMensaje('No hay turno seleccionado.', true);
    return;
  }

  const payload = {
    id: Number(inputId?.value ?? turnoActual.id),
    fecha: inputFecha?.value || turnoActual.fecha,
    odontologo: { id: Number(inputOdontologo?.value ?? turnoActual.odontologo?.id) },
    paciente: { id: Number(inputPaciente?.value ?? turnoActual.paciente?.id) },
  };

  try {
    const res = await fetch('/turno', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);

    mostrarMensaje(`Turno #${payload.id} actualizado.`, false);
    ocultarPanel();
    form?.reset();
    turnoActual = null;
    await cargarTurnos();
  } catch (err) {
    mostrarMensaje(`Error al actualizar: ${err.message}`, true);
  }
}

function mostrarPanel() {
  if (editPanel) editPanel.style.display = 'block';
  if (responseBox) responseBox.style.display = 'none';
}

function ocultarPanel() {
  if (editPanel) editPanel.style.display = 'none';
}

function mostrarMensaje(texto, esError) {
  if (!responseBox) return;
  responseBox.textContent = texto;
  responseBox.className = esError ? 'text-danger' : 'text-success';
  responseBox.style.display = 'block';
}

function formatearFecha(valor) {
  if (!valor) return '-';
  try {
    const date = new Date(valor);
    if (Number.isNaN(date.getTime())) return valor;
    return date.toLocaleString();
  } catch (e) {
    return valor;
  }
}

function normalizarFecha(valor) {
  if (!valor) return '';
  if (valor.length >= 16) return valor.slice(0, 16);
  return valor;
}
