document.addEventListener('DOMContentLoaded', () => {
  const tbody = document.getElementById('odontologoTableBody');

  cargarOdontologos();

  async function cargarOdontologos() {
    if (!tbody) return;
    tbody.innerHTML = `<tr><td colspan="4">Cargando...</td></tr>`;
    try {
      const res = await fetch('/odontologo', { method: 'GET' });
      if (!res.ok) throw new Error(`Error HTTP ${res.status}`);
      const data = await res.json();

      if (!Array.isArray(data) || data.length === 0) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-muted">Sin odontólogos registrados</td></tr>`;
        return;
      }

      tbody.innerHTML = '';
      for (const odontologo of data) {
        const tr = document.createElement('tr');
        tr.id = `tr_${odontologo.id}`;

        const tdId = document.createElement('td');
        tdId.textContent = odontologo.id ?? '';

        const tdNombre = document.createElement('td');
        tdNombre.textContent = (odontologo.nombre || '').toString().toUpperCase();

        const tdApellido = document.createElement('td');
        tdApellido.textContent = (odontologo.apellido || '').toString().toUpperCase();

        const tdMatricula = document.createElement('td');
        tdMatricula.textContent = odontologo.matricula ?? '';

        tr.append(tdId, tdNombre, tdApellido, tdMatricula);
        tbody.appendChild(tr);
      }
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="4" class="text-danger">Error: ${err.message}</td></tr>`;
    }
  }

});
