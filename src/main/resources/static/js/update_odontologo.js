let odontologoActual = null;

window.addEventListener('load', () => {
  const formBuscarId = document.querySelector('#buscar_por_id_form');
  const formBuscarMatricula = document.querySelector('#buscar_por_matricula_form');
  const formActualizar = document.querySelector('#update_odontologo_form');
  const panelEdicion = document.querySelector('#panel_edicion');
  const responseBox = document.querySelector('#response');

  formBuscarId?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const id = document.querySelector('#buscar_id')?.value.trim();
    if (!id) {
      mostrarMensaje('Ingresá un ID válido.', true);
      return;
    }
    await cargarOdontologo(`/odontologo/${encodeURIComponent(id)}`);
  });

  formBuscarMatricula?.addEventListener('submit', async (event) => {
    event.preventDefault();
    const matricula = document.querySelector('#buscar_matricula')?.value.trim();
    if (!matricula) {
      mostrarMensaje('Ingresá una matrícula válida.', true);
      return;
    }
    await cargarOdontologo(`/odontologo/matricula/${encodeURIComponent(matricula)}`);
  });

  formActualizar?.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!odontologoActual || !odontologoActual.id) {
      mostrarMensaje('Primero buscá un odontólogo.', true);
      return;
    }

    const payload = {
      nombre: document.querySelector('#odontologo_nombre')?.value.trim() || '',
      apellido: document.querySelector('#odontologo_apellido')?.value.trim() || '',
      matricula: document.querySelector('#odontologo_matricula')?.value.trim() || '',
    };

    const odontologoId = odontologoActual.id;
    try {
      const res = await fetch(`/odontologo?id=${odontologoId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      mostrarMensaje(`Odontólogo #${odontologoId} actualizado.`, false);
    } catch (err) {
      mostrarMensaje(`No se pudo actualizar: ${err.message}`, true);
    }
  });

  document.querySelector('#cancelar_edicion')?.addEventListener('click', () => {
    panelEdicion?.classList.add('d-none');
    formActualizar?.reset();
    odontologoActual = null;
    ocultarMensaje();
  });

  async function cargarOdontologo(url) {
    try {
      const res = await fetch(url);
      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `Error HTTP ${res.status}`);
      }
      const data = await res.json();
      if (!data) throw new Error('No se encontró el odontólogo');
      odontologoActual = data;
      poblarFormulario(data);
      mostrarMensaje('Odontólogo listo para editar.', false);
    } catch (err) {
      panelEdicion?.classList.add('d-none');
      mostrarMensaje(`No se pudo obtener el odontólogo: ${err.message}`, true);
    }
  }

  function poblarFormulario(data) {
    panelEdicion?.classList.remove('d-none');
    const idInput = document.querySelector('#odontologo_id');
    const nombreInput = document.querySelector('#odontologo_nombre');
    const apellidoInput = document.querySelector('#odontologo_apellido');
    const matriculaInput = document.querySelector('#odontologo_matricula');

    if (idInput) idInput.value = data.id ?? '';
    if (nombreInput) nombreInput.value = data.nombre ?? '';
    if (apellidoInput) apellidoInput.value = data.apellido ?? '';
    if (matriculaInput) matriculaInput.value = data.matricula ?? '';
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
