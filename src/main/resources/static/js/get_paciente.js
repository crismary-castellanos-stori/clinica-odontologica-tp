// /js/pacientes.js
'use strict';

document.addEventListener('DOMContentLoaded', () => {
  const tbody = document.getElementById('pacienteTableBody');
  const editPanel = document.getElementById('div_paciente_updating');
  const form = document.getElementById('update_paciente_form');
  const cancelBtn = document.getElementById('cancel_edit');
  const responseBox = document.getElementById('response');

  const inputId = document.getElementById('paciente_id');
  const inputNombre = document.getElementById('paciente_nombre');
  const inputApellido = document.getElementById('paciente_apellido');

  let pacienteActual = null;

  // Cargar lista
  cargarPacientes();

  async function cargarPacientes() {
    tbody.innerHTML = `<tr><td colspan="4">Cargando...</td></tr>`;
    try {
      const res = await fetch('/paciente', { method: 'GET' });
      if (!res.ok) throw new Error(`Error HTTP ${res.status}`);
      const data = await res.json();

      if (!Array.isArray(data) || data.length === 0) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-muted">Sin pacientes</td></tr>`;
        return;
      }

      tbody.innerHTML = '';
      for (const paciente of data) {
        const tr = document.createElement('tr');
        tr.id = `tr_${paciente.id}`;

        const tdId = document.createElement('td');
        // Botón id que también permite editar
        const btnId = document.createElement('button');
        btnId.className = 'btn btn-sm btn-info';
        btnId.textContent = paciente.id;
        btnId.dataset.action = 'edit';
        btnId.dataset.id = paciente.id;
        tdId.appendChild(btnId);

        const tdNombre = document.createElement('td');
        tdNombre.className = 'td_nombre';
        tdNombre.textContent = (paciente.nombre || '').toString().toUpperCase();

        const tdApellido = document.createElement('td');
        tdApellido.className = 'td_apellido';
        tdApellido.textContent = (paciente.apellido || '').toString().toUpperCase();

        const tdAcciones = document.createElement('td');
        const btnEditar = document.createElement('button');
        btnEditar.className = 'btn btn-sm btn-primary me-2';
        btnEditar.textContent = 'Editar';
        btnEditar.dataset.action = 'edit';
        btnEditar.dataset.id = paciente.id;

        const btnEliminar = document.createElement('button');
        btnEliminar.className = 'btn btn-sm btn-danger';
        btnEliminar.textContent = 'Eliminar';
        btnEliminar.dataset.action = 'delete';
        btnEliminar.dataset.id = paciente.id;

        tdAcciones.append(btnEditar, btnEliminar);

        tr.append(tdId, tdNombre, tdApellido, tdAcciones);
        tbody.appendChild(tr);
      }
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="4" class="text-danger">Error: ${err.message}</td></tr>`;
    }
  }

  // Delegación: editar / eliminar
  tbody.addEventListener('click', async (ev) => {
    const btn = ev.target.closest('button[data-action]');
    if (!btn) return;

    const id = btn.dataset.id;
    const action = btn.dataset.action;

    if (action === 'edit') {
      await cargarPacienteEnFormulario(id);
    } else if (action === 'delete') {
      await eliminarPaciente(id);
    }
  });

  async function cargarPacienteEnFormulario(id) {
    try {
      const res = await fetch(`/paciente/${encodeURIComponent(id)}`, { method: 'GET' });
      if (!res.ok) throw new Error(`No se pudo obtener el paciente (HTTP ${res.status})`);
      const p = await res.json();

      pacienteActual = p;
      inputId.value = p.id ?? id;
      inputNombre.value = p.nombre ?? '';
      inputApellido.value = p.apellido ?? '';

      responseBox.style.display = 'none';
      editPanel.style.display = 'block';
      inputNombre.focus();
    } catch (err) {
      mostrarMensaje(`Error al cargar paciente: ${err.message}`, true);
    }
  }

  async function eliminarPaciente(id) {
    if (!confirm(`¿Eliminar paciente #${id}?`)) return;
    try {
      const res = await fetch(`/paciente/${encodeURIComponent(id)}`, { method: 'DELETE' });
      if (!res.ok) throw new Error(`No se pudo eliminar (HTTP ${res.status})`);
      // Quitar fila del DOM
      const tr = document.getElementById(`tr_${id}`);
      tr?.remove();
      mostrarMensaje(`Paciente #${id} eliminado.`, false);
    } catch (err) {
      mostrarMensaje(`Error al eliminar: ${err.message}`, true);
    }
  }

  // Guardar edición
  form.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const id = inputId.value.trim();
    if (!id) {
      mostrarMensaje('ID inválido.', true);
      return;
    }

    if (!pacienteActual) {
      mostrarMensaje('No hay paciente cargado.', true);
      return;
    }

    const payload = {
      ...pacienteActual,
      id: Number(id),
      nombre: inputNombre.value.trim(),
      apellido: inputApellido.value.trim(),
    };

    try {
      const res = await fetch('/paciente', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) throw new Error(`No se pudo actualizar (HTTP ${res.status})`);

      // Refrescar fila mostrada
      const tr = document.getElementById(`tr_${id}`);
      tr?.querySelector('.td_nombre')?.replaceChildren(document.createTextNode(payload.nombre.toUpperCase()));
      tr?.querySelector('.td_apellido')?.replaceChildren(document.createTextNode(payload.apellido.toUpperCase()));

      mostrarMensaje(`Paciente #${id} actualizado.`, false);
      // Ocultar panel
      editPanel.style.display = 'none';
      form.reset();
      pacienteActual = null;
    } catch (err) {
      mostrarMensaje(`Error al actualizar: ${err.message}`, true);
    }
  });

  cancelBtn.addEventListener('click', () => {
    editPanel.style.display = 'none';
    form.reset();
    responseBox.style.display = 'none';
    pacienteActual = null;
  });

  function mostrarMensaje(texto, esError = false) {
    responseBox.textContent = texto;
    responseBox.className = esError ? 'text-danger' : 'text-success';
    responseBox.style.display = 'block';
  }

  // Marcar nav activo según ruta (opcional)
  (function marcarNav() {
    const pathname = window.location.pathname;
    // ajustá la lógica según tus rutas
    if (pathname.endsWith('/index.html') || pathname === '/' ) {
      document.querySelectorAll('.nav-link').forEach(a => a.classList.remove('active'));
      document.querySelector('.nav-link[href="index.html"]')?.classList.add('active');
    }
  })();
});
