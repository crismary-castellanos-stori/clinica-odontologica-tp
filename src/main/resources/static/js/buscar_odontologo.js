window.addEventListener('load', () => {
  const formId = document.querySelector('#buscar_por_id_form');
  const formMatricula = document.querySelector('#buscar_por_matricula_form');
  const resultado = document.querySelector('#resultado_busqueda');
  const infoOdontologo = document.querySelector('#info_odontologo');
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

  formMatricula?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const matricula = document.querySelector('#buscar_matricula')?.value.trim();
    if (!matricula) {
      mostrarError('Ingresá una matrícula válida.');
      return;
    }
    await buscarPorMatricula(matricula);
  });

  async function buscarPorId(id) {
    try {
      const res = await fetch(`/odontologo/${encodeURIComponent(id)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const odontologo = await res.json();
      await mostrarDetalleCompleto(odontologo.id);
    } catch (err) {
      mostrarError(`Error: ${err.message}`);
    }
  }

  async function buscarPorMatricula(matricula) {
    try {
      const res = await fetch(`/odontologo/matricula/${encodeURIComponent(matricula)}`);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const odontologo = await res.json();
      await mostrarDetalleCompleto(odontologo.id);
    } catch (err) {
      mostrarError(`Error: ${err.message}`);
    }
  }

  async function mostrarDetalleCompleto(id) {
    try {
      const res = await fetch(`/odontologo/${encodeURIComponent(id)}/detalle`);
      if (!res.ok) {
        throw new Error(`Error HTTP ${res.status}`);
      }
      const data = await res.json();
      mostrarOdontologoConTurnos(data);
    } catch (err) {
      mostrarError(`Error al obtener detalles: ${err.message}`);
    }
  }

  function mostrarOdontologoConTurnos(data) {
    const odontologo = data.odontologo;
    const turnos = data.turnos || [];

    if (infoOdontologo) {
      infoOdontologo.innerHTML = `
        <p><strong>ID:</strong> ${odontologo.id ?? '-'}</p>
        <p><strong>Nombre:</strong> ${odontologo.nombre ?? ''} ${odontologo.apellido ?? ''}</p>
        <p><strong>Matrícula:</strong> ${odontologo.matricula ?? ''}</p>
      `;
    }

    if (listaTurnos) {
      if (turnos.length === 0) {
        listaTurnos.innerHTML = '<p class="text-muted mb-0">Este odontólogo no tiene turnos registrados.</p>';
      } else {
        let html = `<p class="mb-2"><strong>Total de turnos:</strong> ${data.cantidadTurnos}</p>`;
        html += '<div class="table-responsive"><table class="table table-sm table-striped"><thead><tr><th>ID</th><th>Fecha</th><th>Paciente</th></tr></thead><tbody>';
        
        turnos.forEach(turno => {
          const fecha = turno.fecha ? new Date(turno.fecha).toLocaleString() : '-';
          const paciente = turno.paciente 
            ? `${turno.paciente.nombre ?? ''} ${turno.paciente.apellido ?? ''}`.trim() 
            : '-';
          html += `<tr><td>${turno.id ?? '-'}</td><td>${fecha}</td><td>${paciente}</td></tr>`;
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
    if (infoOdontologo) infoOdontologo.innerHTML = '';
    if (listaTurnos) listaTurnos.innerHTML = '';
  }
});
