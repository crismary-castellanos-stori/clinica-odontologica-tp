package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.service.OdontologoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OdontologoController.class)
public class OdontologoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OdontologoService odontologoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Odontologo odontologo;

    @BeforeEach
    void setup() {
        odontologo = new Odontologo(1L, "Julián", "Álvarez", "MAT-001");
    }

    @Test
    void buscarTodos_retornaLista() throws Exception {
        List<Odontologo> odontologos = new ArrayList<>();
        odontologos.add(odontologo);
        when(odontologoService.obtenerOdontologos()).thenReturn(odontologos);

        mockMvc.perform(get("/odontologo"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Julián"))
                .andExpect(jsonPath("$[0].apellido").value("Álvarez"))
                .andExpect(jsonPath("$[0].matricula").value("MAT-001"));
    }

    @Test
    void buscarPorId_existe_retornaOk() throws Exception {
        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));

        mockMvc.perform(get("/odontologo/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Julián"))
                .andExpect(jsonPath("$.apellido").value("Álvarez"))
                .andExpect(jsonPath("$.matricula").value("MAT-001"));
    }

    @Test
    void buscarPorId_noExiste_retornaNotFound() throws Exception {
        when(odontologoService.obtenerOdontologo(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/odontologo/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorMatricula_existe_retornaOk() throws Exception {
        when(odontologoService.obtenerOdontologoPorMatricula("MAT-001")).thenReturn(Optional.of(odontologo));

        mockMvc.perform(get("/odontologo/matricula/MAT-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("MAT-001"));
    }

    @Test
    void buscarPorMatricula_noExiste_retornaNotFound() throws Exception {
        when(odontologoService.obtenerOdontologoPorMatricula("MAT-999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/odontologo/matricula/MAT-999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void guardar_valido_retornaCreated() throws Exception {
        Odontologo nuevoOdontologo = new Odontologo(null, "Agustina", "Pérez", "MAT-002");
        Odontologo odontologoGuardado = new Odontologo(2L, "Agustina", "Pérez", "MAT-002");

        when(odontologoService.obtenerOdontologoPorMatricula("MAT-002")).thenReturn(Optional.empty());
        when(odontologoService.guardarOdontologo(any(Odontologo.class))).thenReturn(odontologoGuardado);

        mockMvc.perform(post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoOdontologo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nombre").value("Agustina"))
                .andExpect(jsonPath("$.matricula").value("MAT-002"));
    }

    @Test
    void guardar_sinNombre_retornaBadRequest() throws Exception {
        Odontologo odontologoInvalido = new Odontologo(null, null, "Pérez", "MAT-002");

        mockMvc.perform(post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odontologoInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El nombre es obligatorio"));
    }

    @Test
    void guardar_sinMatricula_retornaBadRequest() throws Exception {
        Odontologo odontologoInvalido = new Odontologo(null, "Agustina", "Pérez", null);

        mockMvc.perform(post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odontologoInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("La matrícula es obligatoria"));
    }

    @Test
    void guardar_errorServicio_retornaInternalServerError() throws Exception {
        Odontologo nuevoOdontologo = new Odontologo(null, "Agustina", "Pérez", "MAT-002");

        when(odontologoService.obtenerOdontologoPorMatricula("MAT-002")).thenReturn(Optional.empty());
        when(odontologoService.guardarOdontologo(any(Odontologo.class))).thenReturn(null);

        mockMvc.perform(post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoOdontologo)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizar_existe_retornaOk() throws Exception {
        Odontologo odontologoActualizado = new Odontologo(1L, "Julián Carlos", "Álvarez", "MAT-001");

        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));
        when(odontologoService.obtenerOdontologoPorMatricula("MAT-001")).thenReturn(Optional.of(odontologo));

        mockMvc.perform(put("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odontologoActualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Julián Carlos"));
    }

    @Test
    void actualizar_noExiste_retornaNotFound() throws Exception {
        Odontologo odontologoActualizado = new Odontologo(999L, "Julián", "Álvarez", "MAT-001");

        when(odontologoService.obtenerOdontologo(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odontologoActualizado)))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizar_sinMatricula_retornaBadRequest() throws Exception {
        Odontologo odontologoActualizado = new Odontologo(1L, "Julián", "Álvarez", null);

        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));
        when(odontologoService.obtenerOdontologoPorMatricula(null)).thenReturn(Optional.empty());

        mockMvc.perform(put("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odontologoActualizado)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("La matrícula es obligatoria"));
    }

    @Test
    void eliminar_existe_retornaOk() throws Exception {
        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));

        mockMvc.perform(delete("/odontologo/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Odontólogo eliminado correctamente"));
    }

    @Test
    void eliminar_noExiste_retornaNotFound() throws Exception {
        when(odontologoService.obtenerOdontologo(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/odontologo/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Odontólogo no encontrado"));
    }

    @Test
    void guardar_matriculaDuplicada_retornaBadRequest() throws Exception {
        Odontologo nuevoOdontologo = new Odontologo(null, "Agustina", "Pérez", "MAT-002");

        when(odontologoService.obtenerOdontologoPorMatricula("MAT-002")).thenReturn(Optional.of(odontologo));

        mockMvc.perform(post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoOdontologo)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Ya existe un odontólogo registrado con esa matrícula"));
    }
}

