window.addEventListener('load', () => {
  const form = document.querySelector('#add_new_turno');
  const responseBox = document.querySelector('#response');
  const selectOdontologo = document.querySelector('#odontologo_id');
  const selectPaciente = document.querySelector('#paciente_id');

  if (!form) {
    console.warn('No se encontró el formulario #add_new_turno');
    return;
  }

  // Cargar odontólogos y pacientes al iniciar
  cargarOdontologos();
  cargarPacientes();

  form.addEventListener('submit', async (event) => {
    event.preventDefault();

    const payload = construirPayload();
    if (!payload) {
      mostrarMensaje('Completá los campos obligatorios.', true);
      return;
    }

    try {
      const res = await fetch('/turno', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      form.reset();
      // Recargar los selects después de guardar
      cargarOdontologos();
      cargarPacientes();
      mostrarMensaje('Turno guardado correctamente.', false);
    } catch (err) {
      mostrarMensaje(`No se pudo guardar el turno: ${err.message}`, true);
    }
  });

  async function cargarOdontologos() {
    if (!selectOdontologo) return;
    try {
      const res = await fetch('/odontologo');
      if (!res.ok) throw new Error(`Error HTTP ${res.status}`);
      const odontologos = await res.json();
      
      // Limpiar opciones excepto la primera
      selectOdontologo.innerHTML = '<option value="">Seleccionar odontólogo...</option>';
      
      if (Array.isArray(odontologos) && odontologos.length > 0) {
        odontologos.forEach(odontologo => {
          const option = document.createElement('option');
          option.value = odontologo.id;
          option.textContent = `${odontologo.nombre} ${odontologo.apellido} (${odontologo.matricula})`;
          selectOdontologo.appendChild(option);
        });
      } else {
        const option = document.createElement('option');
        option.value = '';
        option.textContent = 'No hay odontólogos disponibles';
        option.disabled = true;
        selectOdontologo.appendChild(option);
      }
    } catch (err) {
      console.error('Error al cargar odontólogos:', err);
      const option = document.createElement('option');
      option.value = '';
      option.textContent = 'Error al cargar odontólogos';
      option.disabled = true;
      selectOdontologo.appendChild(option);
    }
  }

  async function cargarPacientes() {
    if (!selectPaciente) return;
    try {
      const res = await fetch('/paciente');
      if (!res.ok) throw new Error(`Error HTTP ${res.status}`);
      const pacientes = await res.json();
      
      // Limpiar opciones excepto la primera
      selectPaciente.innerHTML = '<option value="">Seleccionar paciente...</option>';
      
      if (Array.isArray(pacientes) && pacientes.length > 0) {
        pacientes.forEach(paciente => {
          const option = document.createElement('option');
          option.value = paciente.id;
          option.textContent = `${paciente.nombre} ${paciente.apellido} (${paciente.email})`;
          selectPaciente.appendChild(option);
        });
      } else {
        const option = document.createElement('option');
        option.value = '';
        option.textContent = 'No hay pacientes disponibles';
        option.disabled = true;
        selectPaciente.appendChild(option);
      }
    } catch (err) {
      console.error('Error al cargar pacientes:', err);
      const option = document.createElement('option');
      option.value = '';
      option.textContent = 'Error al cargar pacientes';
      option.disabled = true;
      selectPaciente.appendChild(option);
    }
  }

  function construirPayload() {
    const fecha = document.querySelector('#fecha')?.value;
    const odontologoId = document.querySelector('#odontologo_id')?.value;
    const pacienteId = document.querySelector('#paciente_id')?.value;

    if (!fecha || !odontologoId || !pacienteId) return null;

    return {
      fecha,
      odontologo: { id: Number(odontologoId) },
      paciente: { id: Number(pacienteId) },
    };
  }

  function mostrarMensaje(texto, esError) {
    if (!responseBox) return;
    responseBox.textContent = texto;
    responseBox.className = `alert ${esError ? 'alert-danger' : 'alert-success'}`;
    responseBox.style.display = 'block';
  }
});
