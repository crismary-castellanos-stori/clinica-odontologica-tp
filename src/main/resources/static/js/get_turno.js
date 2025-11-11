document.addEventListener('DOMContentLoaded', () => {
  const tbody = document.getElementById('turnoTableBody');

  cargarTurnos();

  async function cargarTurnos() {
    if (!tbody) return;
    tbody.innerHTML = `<tr><td colspan="4">Cargando...</td></tr>`;
    try {
      const res = await fetch('/turno');
      if (!res.ok) throw new Error(`Error HTTP ${res.status}`);
      const data = await res.json();

      if (!Array.isArray(data) || data.length === 0) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-muted">Sin turnos registrados</td></tr>`;
        return;
      }

      tbody.innerHTML = '';
      data.forEach((turno) => {
        const tr = document.createElement('tr');
        tr.id = `tr_${turno.id}`;

        const fecha = formatearFecha(turno.fecha);
        const odontologo = `${turno.odontologo?.nombre ?? ''} ${turno.odontologo?.apellido ?? ''}`.trim();
        const paciente = `${turno.paciente?.nombre ?? ''} ${turno.paciente?.apellido ?? ''}`.trim();

        const tdId = document.createElement('td');
        tdId.textContent = turno.id ?? '';

        const tdFecha = document.createElement('td');
        tdFecha.textContent = fecha;

        const tdOdontologo = document.createElement('td');
        tdOdontologo.textContent = odontologo || '-';

        const tdPaciente = document.createElement('td');
        tdPaciente.textContent = paciente || '-';

        tr.append(tdId, tdFecha, tdOdontologo, tdPaciente);
        tbody.appendChild(tr);
      });
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="4" class="text-danger">Error: ${err.message}</td></tr>`;
    }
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
});
