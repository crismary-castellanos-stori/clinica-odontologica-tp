// /js/pacientes.js
'use strict';

document.addEventListener('DOMContentLoaded', () => {
  const tbody = document.getElementById('pacienteTableBody');

  cargarPacientes();

  async function cargarPacientes() {
    if (!tbody) return;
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
        tdId.textContent = paciente.id ?? '';

        const tdNombre = document.createElement('td');
        tdNombre.textContent = (paciente.nombre || '').toString().toUpperCase();

        const tdApellido = document.createElement('td');
        tdApellido.textContent = (paciente.apellido || '').toString().toUpperCase();

        const tdEmail = document.createElement('td');
        tdEmail.textContent = paciente.email ?? '';

        tr.append(tdId, tdNombre, tdApellido, tdEmail);
        tbody.appendChild(tr);
      }
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="4" class="text-danger">Error: ${err.message}</td></tr>`;
    }
  }
});
