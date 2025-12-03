let turnoActual = null;

window.addEventListener('load', () => {
  const buscarForm = document.querySelector('#buscar_turno_form');
  const updateForm = document.querySelector('#update_turno_form');
  const panel = document.querySelector('#panel_edicion');
  const responseBox = document.querySelector('#response');
  const cancelarBtn = document.querySelector('#cancelar_edicion');

  const inputId = document.querySelector('#turno_id');
  const inputFecha = document.querySelector('#turno_fecha');
  const inputOdontologo = document.querySelector('#turno_odontologo');
  const inputPaciente = document.querySelector('#turno_paciente');

  buscarForm?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#buscar_id')?.value.trim();
    if (!id) {
      mostrarMensaje('Ingresá un ID válido.', true);
      return;
    }
    try {
      const res = await fetch(`/turno/${encodeURIComponent(id)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      turnoActual = await res.json();
      poblarFormulario(turnoActual);
      mostrarMensaje(`Turno #${turnoActual.id} listo para editar.`, false);
      panel?.classList.remove('d-none');
    } catch (err) {
      panel?.classList.add('d-none');
      mostrarMensaje(`No se pudo obtener el turno: ${err.message}`, true);
    }
  });

  updateForm?.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!turnoActual) {
      mostrarMensaje('Primero buscá un turno.', true);
      return;
    }

    const turnoId = turnoActual.id;
    const payload = {
      fecha: inputFecha?.value || turnoActual.fecha,
      odontologoId: Number(inputOdontologo?.value ?? turnoActual.odontologo?.id),
      pacienteId: Number(inputPaciente?.value ?? turnoActual.paciente?.id),
    };

    try {
      const res = await fetch(`/turno?id=${turnoId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `HTTP ${res.status}`);
      }
      mostrarMensaje(`Turno #${turnoId} actualizado.`, false);
    } catch (err) {
      mostrarMensaje(`No se pudo actualizar: ${err.message}`, true);
    }
  });

  cancelarBtn?.addEventListener('click', () => {
    panel?.classList.add('d-none');
    updateForm?.reset();
    turnoActual = null;
    ocultarMensaje();
  });

  function poblarFormulario(turno) {
    if (inputId) inputId.value = turno.id ?? '';
    if (inputFecha) inputFecha.value = normalizarFecha(turno.fecha);
    if (inputOdontologo) inputOdontologo.value = turno.odontologo?.id ?? '';
    if (inputPaciente) inputPaciente.value = turno.paciente?.id ?? '';
  }

  function normalizarFecha(valor) {
    if (!valor) return '';
    if (valor.length >= 16) return valor.slice(0, 16);
    return valor;
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.classList.remove('d-none');
  }

  function ocultarMensaje() {
    responseBox?.classList.add('d-none');
  }
});
