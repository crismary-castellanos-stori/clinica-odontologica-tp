let pacienteActual = null;

window.addEventListener('load', () => {
  const formBuscarId = document.querySelector('#buscar_por_id_form');
  const formBuscarEmail = document.querySelector('#buscar_por_email_form');
  const formActualizar = document.querySelector('#update_paciente_form');
  const panelEdicion = document.querySelector('#panel_edicion');
  const responseBox = document.querySelector('#response');

  if (formBuscarId) {
    formBuscarId.addEventListener('submit', async (event) => {
      event.preventDefault();
      const id = document.querySelector('#buscar_id')?.value.trim();
      if (!id) {
        mostrarMensaje('Ingresá un ID válido.', true);
        return;
      }
      await cargarPacientePorId(id);
    });
  }

  if (formBuscarEmail) {
    formBuscarEmail.addEventListener('submit', async (event) => {
      event.preventDefault();
      const email = document.querySelector('#buscar_email')?.value.trim();
      if (!email) {
        mostrarMensaje('Ingresá un email válido.', true);
        return;
      }
      await cargarPacientePorEmail(email);
    });
  }

  if (formActualizar) {
    formActualizar.addEventListener('submit', async (event) => {
      event.preventDefault();
      if (!pacienteActual || !pacienteActual.id) {
        mostrarMensaje('Primero buscá un paciente.', true);
        return;
      }

      const payload = construirPayloadDesdeFormulario();
      try {
        const res = await fetch('/paciente', {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload),
        });
        if (!res.ok) {
          const text = await res.text();
          throw new Error(text || `Error HTTP ${res.status}`);
        }
        mostrarMensaje(`Paciente #${payload.id} actualizado.`, false);
      } catch (err) {
        mostrarMensaje(`No se pudo actualizar: ${err.message}`, true);
      }
    });
  }

  document.querySelector('#cancelar_edicion')?.addEventListener('click', () => {
    panelEdicion?.classList.add('d-none');
    formActualizar?.reset();
    pacienteActual = null;
    responseBox?.classList.add('d-none');
  });

  async function cargarPacientePorId(id) {
    try {
      const res = await fetch(`/paciente/${encodeURIComponent(id)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const data = await res.json();
      if (!data) throw new Error('No se encontró el paciente');
      pacienteActual = data;
      poblarFormulario(data);
      mostrarMensaje(`Paciente #${data.id} listo para editar.`, false);
    } catch (err) {
      panelEdicion?.classList.add('d-none');
      mostrarMensaje(`No se pudo obtener el paciente: ${err.message}`, true);
    }
  }

  async function cargarPacientePorEmail(email) {
    try {
      const res = await fetch(`/paciente/email/${encodeURIComponent(email)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const data = await res.json();
      if (!data) throw new Error('No se encontró el paciente');
      pacienteActual = data;
      poblarFormulario(data);
      mostrarMensaje(`Paciente ${data.email} listo para editar.`, false);
    } catch (err) {
      panelEdicion?.classList.add('d-none');
      mostrarMensaje(`No se pudo obtener el paciente: ${err.message}`, true);
    }
  }

  function poblarFormulario(data) {
    panelEdicion?.classList.remove('d-none');
    const idInput = document.querySelector('#paciente_id');
    const nombreInput = document.querySelector('#paciente_nombre');
    const apellidoInput = document.querySelector('#paciente_apellido');
    const emailInput = document.querySelector('#paciente_email');
    const numeroInput = document.querySelector('#paciente_numeroContacto');
    const fechaInput = document.querySelector('#paciente_fechaIngreso');
    const calleInput = document.querySelector('#paciente_domicilio_calle');
    const numeroDomInput = document.querySelector('#paciente_domicilio_numero');
    const localidadInput = document.querySelector('#paciente_domicilio_localidad');
    const provinciaInput = document.querySelector('#paciente_domicilio_provincia');

    if (idInput) idInput.value = data.id ?? '';
    if (nombreInput) nombreInput.value = data.nombre ?? '';
    if (apellidoInput) apellidoInput.value = data.apellido ?? '';
    if (emailInput) emailInput.value = data.email ?? '';
    if (numeroInput) numeroInput.value = data.numeroContacto ?? '';
    if (fechaInput) fechaInput.value = data.fechaIngreso ?? '';

    if (calleInput) calleInput.value = data.domicilio?.calle ?? '';
    if (numeroDomInput) numeroDomInput.value = data.domicilio?.numero ?? '';
    if (localidadInput) localidadInput.value = data.domicilio?.localidad ?? '';
    if (provinciaInput) provinciaInput.value = data.domicilio?.provincia ?? '';
  }

  function construirPayloadDesdeFormulario() {
    const numeroContacto = document.querySelector('#paciente_numeroContacto')?.value.trim();
    const domicilioNumero = document.querySelector('#paciente_domicilio_numero')?.value.trim();

    return {
      id: pacienteActual.id,
      nombre: document.querySelector('#paciente_nombre')?.value.trim() || '',
      apellido: document.querySelector('#paciente_apellido')?.value.trim() || '',
      email: document.querySelector('#paciente_email')?.value.trim() || '',
      numeroContacto: numeroContacto ? Number(numeroContacto) : null,
      fechaIngreso: document.querySelector('#paciente_fechaIngreso')?.value || null,
      domicilio: {
        id: pacienteActual.domicilio?.id ?? null,
        calle: document.querySelector('#paciente_domicilio_calle')?.value.trim() || '',
        numero: domicilioNumero ? Number(domicilioNumero) : null,
        localidad: document.querySelector('#paciente_domicilio_localidad')?.value.trim() || '',
        provincia: document.querySelector('#paciente_domicilio_provincia')?.value.trim() || '',
      },
    };
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.classList.remove('d-none');
  }
});
