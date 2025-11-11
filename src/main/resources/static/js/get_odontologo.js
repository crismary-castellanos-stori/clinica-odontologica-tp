document.addEventListener('DOMContentLoaded', () => {
  const tbody = document.getElementById('odontologoTableBody');
  const editPanel = document.getElementById('div_odontologo_updating');
  const form = document.getElementById('update_odontologo_form');
  const cancelBtn = document.getElementById('cancel_edit');
  const responseBox = document.getElementById('response');

  const inputId = document.getElementById('odontologo_id');
  const inputNombre = document.getElementById('odontologo_nombre');
  const inputApellido = document.getElementById('odontologo_apellido');
  const inputMatricula = document.getElementById('odontologo_matricula');

  let odontologoActual = null;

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
        const btnId = document.createElement('button');
        btnId.className = 'btn btn-sm btn-info';
        btnId.textContent = odontologo.id;
        btnId.dataset.action = 'edit';
        btnId.dataset.id = odontologo.id;
        tdId.appendChild(btnId);

        const tdNombre = document.createElement('td');
        tdNombre.className = 'td_nombre';
        tdNombre.textContent = (odontologo.nombre || '').toString().toUpperCase();

        const tdApellido = document.createElement('td');
        tdApellido.className = 'td_apellido';
        tdApellido.textContent = (odontologo.apellido || '').toString().toUpperCase();

        const tdAcciones = document.createElement('td');
        const spanMatricula = document.createElement('span');
        spanMatricula.className = 'badge text-bg-secondary me-3';
        spanMatricula.textContent = odontologo.matricula || '';

        const btnEditar = document.createElement('button');
        btnEditar.className = 'btn btn-sm btn-primary me-2';
        btnEditar.textContent = 'Editar';
        btnEditar.dataset.action = 'edit';
        btnEditar.dataset.id = odontologo.id;

        const btnEliminar = document.createElement('button');
        btnEliminar.className = 'btn btn-sm btn-danger';
        btnEliminar.textContent = 'Eliminar';
        btnEliminar.dataset.action = 'delete';
        btnEliminar.dataset.id = odontologo.id;

        tdAcciones.append(spanMatricula, btnEditar, btnEliminar);

        tr.append(tdId, tdNombre, tdApellido, tdAcciones);
        tbody.appendChild(tr);
      }
    } catch (err) {
      tbody.innerHTML = `<tr><td colspan="4" class="text-danger">Error: ${err.message}</td></tr>`;
    }
  }

  tbody?.addEventListener('click', async (event) => {
    const btn = event.target.closest('button[data-action]');
    if (!btn) return;
    const id = btn.dataset.id;
    const action = btn.dataset.action;

    if (action === 'edit') {
      await cargarOdontologoEnFormulario(id);
    } else if (action === 'delete') {
      await eliminarOdontologo(id);
    }
  });

  async function cargarOdontologoEnFormulario(id) {
    try {
      const res = await fetch(`/odontologo/${encodeURIComponent(id)}`);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      odontologoActual = data;

      if (inputId) inputId.value = data.id ?? '';
      if (inputNombre) inputNombre.value = data.nombre ?? '';
      if (inputApellido) inputApellido.value = data.apellido ?? '';
      if (inputMatricula) inputMatricula.value = data.matricula ?? '';

      responseBox.style.display = 'none';
      editPanel.style.display = 'block';
      inputNombre?.focus();
    } catch (err) {
      mostrarMensaje(`Error al cargar odontólogo: ${err.message}`, true);
    }
  }

  async function eliminarOdontologo(id) {
    if (!confirm(`¿Eliminar odontólogo #${id}?`)) return;
    try {
      const res = await fetch(`/odontologo/${encodeURIComponent(id)}`, { method: 'DELETE' });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      document.getElementById(`tr_${id}`)?.remove();
      mostrarMensaje(`Odontólogo #${id} eliminado.`, false);
    } catch (err) {
      mostrarMensaje(`Error al eliminar: ${err.message}`, true);
    }
  }

  form?.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!odontologoActual) {
      mostrarMensaje('No hay odontólogo cargado.', true);
      return;
    }

    const payload = {
      id: odontologoActual.id,
      nombre: inputNombre?.value.trim() || '',
      apellido: inputApellido?.value.trim() || '',
      matricula: inputMatricula?.value.trim() || '',
    };

    try {
      const res = await fetch('/odontologo', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);

      const tr = document.getElementById(`tr_${payload.id}`);
      tr?.querySelector('.td_nombre')?.replaceChildren(document.createTextNode(payload.nombre.toUpperCase()));
      tr?.querySelector('.td_apellido')?.replaceChildren(document.createTextNode(payload.apellido.toUpperCase()));
      tr?.querySelector('.badge')?.replaceChildren(document.createTextNode(payload.matricula));

      mostrarMensaje(`Odontólogo #${payload.id} actualizado.`, false);
      editPanel.style.display = 'none';
      form.reset();
      odontologoActual = null;
    } catch (err) {
      mostrarMensaje(`Error al actualizar: ${err.message}`, true);
    }
  });

  cancelBtn?.addEventListener('click', () => {
    editPanel.style.display = 'none';
    form?.reset();
    responseBox.style.display = 'none';
    odontologoActual = null;
  });

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = esError ? 'text-danger' : 'text-success';
    responseBox.style.display = 'block';
  }
});
