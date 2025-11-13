window.addEventListener('load', () => {
  const formId = document.querySelector('#buscar_por_id_form');
  const formEmail = document.querySelector('#buscar_por_email_form');
  const resultado = document.querySelector('#resultado_busqueda');
  const infoPaciente = document.querySelector('#info_paciente');
  const listaTurnos = document.querySelector('#lista_turnos');

  formId?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#buscar_id')?.value.trim();
    if (!id) {
      mostrarError('Ingresá un ID válido.');
      return;
    }
    await buscarPorId(id);
  });

  formEmail?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const email = document.querySelector('#buscar_email')?.value.trim();
    if (!email) {
      mostrarError('Ingresá un email válido.');
      return;
    }
    await buscarPorEmail(email);
  });

  async function buscarPorId(id) {
    try {
      // Primero buscar el paciente básico
      const resPaciente = await fetch(`/paciente/${encodeURIComponent(id)}`);
      if (!resPaciente.ok) {
        const text = await resPaciente.text();
        throw new Error(text || `Error HTTP ${resPaciente.status}`);
      }
      const paciente = await resPaciente.json();
      
      // Luego obtener el detalle con turnos
      await mostrarDetalleCompleto(paciente.id);
    } catch (err) {
      mostrarError(`Error: ${err.message}`);
    }
  }

  async function buscarPorEmail(email) {
    try {
      const res = await fetch(`/paciente/email/${encodeURIComponent(email)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const paciente = await res.json();
      await mostrarDetalleCompleto(paciente.id);
    } catch (err) {
      mostrarError(`Error: ${err.message}`);
    }
  }

  async function mostrarDetalleCompleto(id) {
    try {
      const res = await fetch(`/paciente/${encodeURIComponent(id)}/detalle`);
      if (!res.ok) {
        throw new Error(`Error HTTP ${res.status}`);
      }
      const data = await res.json();
      mostrarPacienteConTurnos(data);
    } catch (err) {
      mostrarError(`Error al obtener detalles: ${err.message}`);
    }
  }

  function mostrarPacienteConTurnos(data) {
    const paciente = data.paciente;
    const turnos = data.turnos || [];
    
    const domicilio = paciente.domicilio
      ? `${paciente.domicilio.calle ?? ''} ${paciente.domicilio.numero ?? ''} - ${paciente.domicilio.localidad ?? ''}, ${paciente.domicilio.provincia ?? ''}`.trim()
      : 'Sin domicilio registrado';

    if (infoPaciente) {
      infoPaciente.innerHTML = `
        <p><strong>ID:</strong> ${paciente.id ?? '-'}</p>
        <p><strong>Nombre:</strong> ${paciente.nombre ?? ''} ${paciente.apellido ?? ''}</p>
        <p><strong>Email:</strong> ${paciente.email ?? ''}</p>
        <p><strong>Teléfono:</strong> ${paciente.numeroContacto ?? ''}</p>
        <p><strong>Fecha ingreso:</strong> ${paciente.fechaIngreso ?? ''}</p>
        <p><strong>Domicilio:</strong> ${domicilio}</p>
      `;
    }

    if (listaTurnos) {
      if (turnos.length === 0) {
        listaTurnos.innerHTML = '<p class="text-muted mb-0">Este paciente no tiene turnos registrados.</p>';
      } else {
        let html = `<p class="mb-2"><strong>Total de turnos:</strong> ${data.cantidadTurnos}</p>`;
        html += '<div class="table-responsive"><table class="table table-sm table-striped"><thead><tr><th>ID</th><th>Fecha</th><th>Odontólogo</th></tr></thead><tbody>';
        
        turnos.forEach(turno => {
          const fecha = turno.fecha ? new Date(turno.fecha).toLocaleString() : '-';
          const odontologo = turno.odontologo 
            ? `${turno.odontologo.nombre ?? ''} ${turno.odontologo.apellido ?? ''}`.trim() 
            : '-';
          html += `<tr><td>${turno.id ?? '-'}</td><td>${fecha}</td><td>${odontologo}</td></tr>`;
        });
        
        html += '</tbody></table></div>';
        listaTurnos.innerHTML = html;
      }
    }

    if (resultado) {
      resultado.style.display = 'block';
      resultado.className = 'card card-body shadow-sm mt-4';
    }
  }

  function mostrarError(mensaje) {
    if (resultado) {
      resultado.style.display = 'block';
      resultado.className = 'alert alert-warning mt-4';
      resultado.innerHTML = `<strong>Error:</strong> ${mensaje}`;
    }
    if (infoPaciente) infoPaciente.innerHTML = '';
    if (listaTurnos) listaTurnos.innerHTML = '';
  }
});
