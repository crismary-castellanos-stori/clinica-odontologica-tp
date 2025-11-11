package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.service.PacienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PacienteController.class)
public class PacienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PacienteService pacienteService;

    @Autowired
    private ObjectMapper objectMapper;

    private Paciente paciente;
    private Domicilio domicilio;

    @BeforeEach
    void setup() {
        domicilio = new Domicilio(1, "Av. Principal", 123, "Buenos Aires", "CABA");
        paciente = new Paciente(1L, "Juan", "Pérez", 1234567890, LocalDate.of(2024, 1, 15), domicilio, "juan.perez@example.com");
    }

    @Test
    void buscarTodos_retornaLista() throws Exception {
        List<Paciente> pacientes = new ArrayList<>();
        pacientes.add(paciente);
        when(pacienteService.obtenerPaciente()).thenReturn(pacientes);

        mockMvc.perform(get("/paciente"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Juan"))
                .andExpect(jsonPath("$[0].apellido").value("Pérez"));
    }

    @Test
    void buscarPorId_existe_retornaOk() throws Exception {
        when(pacienteService.obtenerPaciente(1L)).thenReturn(Optional.of(paciente));

        mockMvc.perform(get("/paciente/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellido").value("Pérez"))
                .andExpect(jsonPath("$.email").value("juan.perez@example.com"));
    }

    @Test
    void buscarPorId_noExiste_retornaNotFound() throws Exception {
        when(pacienteService.obtenerPaciente(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/paciente/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarPorEmail_existe_retornaOk() throws Exception {
        when(pacienteService.obtenerPacienteByEmail("juan.perez@example.com")).thenReturn(Optional.of(paciente));

        mockMvc.perform(get("/paciente/email/juan.perez@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("juan.perez@example.com"));
    }

    @Test
    void guardar_valido_retornaCreated() throws Exception {
        Paciente nuevoPaciente = new Paciente(null, "María", "González", 9876543,
                LocalDate.of(2024, 2, 20), domicilio, "maria@example.com");
        Paciente pacienteGuardado = new Paciente(2L, "María", "González", 9876543,
                LocalDate.of(2024, 2, 20), domicilio, "maria@example.com");

        when(pacienteService.obtenerPacienteByEmail("maria@example.com")).thenReturn(Optional.empty());
        when(pacienteService.guardarPaciente(any(Paciente.class))).thenReturn(pacienteGuardado);

        mockMvc.perform(post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoPaciente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nombre").value("María"));
    }

    @Test
    void guardar_sinNombre_retornaBadRequest() throws Exception {
        Paciente pacienteInvalido = new Paciente(null, null, "González", 9876543,
                LocalDate.of(2024, 2, 20), domicilio, "maria@example.com");

        mockMvc.perform(post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El nombre es obligatorio"));
    }

    @Test
    void guardar_sinEmail_retornaBadRequest() throws Exception {
        Paciente pacienteInvalido = new Paciente(null, "María", "González", 9876543,
                LocalDate.of(2024, 2, 20), domicilio, null);

        mockMvc.perform(post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El email es obligatorio"));
    }

    @Test
    void guardar_errorServicio_retornaInternalServerError() throws Exception {
        Paciente nuevoPaciente = new Paciente(null, "María", "González", 9876543,
                LocalDate.of(2024, 2, 20), domicilio, "maria@example.com");

        when(pacienteService.obtenerPacienteByEmail("maria@example.com")).thenReturn(Optional.empty());
        when(pacienteService.guardarPaciente(any(Paciente.class))).thenReturn(null);

        mockMvc.perform(post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoPaciente)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizar_existe_retornaOk() throws Exception {
        Paciente pacienteActualizado = new Paciente(1L, "Juan Carlos", "Pérez", 1234567,
                LocalDate.of(2024, 1, 15), domicilio, "juan.carlos@example.com");

        when(pacienteService.obtenerPaciente(1L)).thenReturn(Optional.of(paciente));

        mockMvc.perform(put("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteActualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Juan Carlos"));
    }

    @Test
    void actualizar_noExiste_retornaNotFound() throws Exception {
        Paciente pacienteActualizado = new Paciente(999L, "Juan", "Pérez", 1234567,
                LocalDate.of(2024, 1, 15), domicilio, "juan@example.com");

        when(pacienteService.obtenerPaciente(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteActualizado)))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminar_existe_retornaOk() throws Exception {
        when(pacienteService.obtenerPaciente(1L)).thenReturn(Optional.of(paciente));

        mockMvc.perform(delete("/paciente/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Paciente eliminado correctamente"));
    }

    @Test
    void eliminar_noExiste_retornaNotFound() throws Exception {
        when(pacienteService.obtenerPaciente(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/paciente/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Paciente no encontrado"));
    }

    @Test
    void guardar_emailDuplicado_retornaBadRequest() throws Exception {
        Paciente nuevoPaciente = new Paciente(null, "María", "González", 9876543,
                LocalDate.of(2024, 2, 20), domicilio, "maria@example.com");

        when(pacienteService.obtenerPacienteByEmail("maria@example.com")).thenReturn(Optional.of(paciente));

        mockMvc.perform(post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoPaciente)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Ya existe un paciente registrado con ese email"));
    }
}

