package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.service.OdontologoService;
import com.clinicaOdontologica.UP.service.PacienteService;
import com.clinicaOdontologica.UP.service.TurnoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TurnoController.class)
public class TurnoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TurnoService turnoService;

    @MockitoBean
    private OdontologoService odontologoService;

    @MockitoBean
    private PacienteService pacienteService;

    private Turno turno;
    private Odontologo odontologo;
    private Paciente paciente;

    @BeforeEach
    void setup() {
        odontologo = new Odontologo(1L, "Julián", "Álvarez", "MAT-001");
        paciente = new Paciente(1L, "Juan", "Pérez", 1234567890,
                LocalDate.of(2024, 1, 15), null, "juan.perez@example.com");
        turno = new Turno(1L, LocalDateTime.of(2024, 12, 15, 10, 30), odontologo, paciente);
    }

    @Test
    void buscarTodos_retornaLista() throws Exception {
        List<Turno> turnos = new ArrayList<>();
        turnos.add(turno);
        when(turnoService.obtenerTurnos()).thenReturn(turnos);

        mockMvc.perform(get("/turno"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].odontologo.id").value(1))
                .andExpect(jsonPath("$[0].paciente.id").value(1));
    }

    @Test
    void buscarPorId_existe_retornaOk() throws Exception {
        when(turnoService.obtenerTurno(1L)).thenReturn(Optional.of(turno));

        mockMvc.perform(get("/turno/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.odontologo.id").value(1))
                .andExpect(jsonPath("$.odontologo.nombre").value("Julián"))
                .andExpect(jsonPath("$.paciente.id").value(1))
                .andExpect(jsonPath("$.paciente.nombre").value("Juan"));
    }

    @Test
    void buscarPorId_noExiste_retornaNotFound() throws Exception {
        when(turnoService.obtenerTurno(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/turno/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void guardar_valido_retornaCreated() throws Exception {
        Turno turnoGuardado = new Turno(2L, LocalDateTime.of(2024, 12, 20, 14, 0), odontologo, paciente);

        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));
        when(pacienteService.obtenerPaciente(1L)).thenReturn(Optional.of(paciente));
        when(turnoService.guardarTurno(any(Turno.class))).thenReturn(turnoGuardado);

        String jsonTurno = "{\n" +
                "  \"fecha\": \"2024-12-20T14:00:00\",\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        mockMvc.perform(post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.odontologo.id").value(1))
                .andExpect(jsonPath("$.paciente.id").value(1));
    }

    @Test
    void guardar_sinFecha_retornaBadRequest() throws Exception {
        String jsonTurno = "{\n" +
                "  \"fecha\": null,\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        mockMvc.perform(post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("La fecha es obligatoria"));
    }

    @Test
    void guardar_sinOdontologo_retornaBadRequest() throws Exception {
        String jsonTurno = "{\n" +
                "  \"fecha\": \"2024-12-20T14:00:00\",\n" +
                "  \"odontologo\": null,\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        mockMvc.perform(post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El odontólogo es obligatorio y debe tener un ID"));
    }

    @Test
    void guardar_odontologoNoExiste_retornaNotFound() throws Exception {
        String jsonTurno = "{\n" +
                "  \"fecha\": \"2024-12-20T14:00:00\",\n" +
                "  \"odontologo\": {\"id\": 999},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        when(odontologoService.obtenerOdontologo(999L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isNotFound())
                .andExpect(content().string("El odontólogo con ID 999 no existe"));
    }

    @Test
    void guardar_pacienteNoExiste_retornaNotFound() throws Exception {
        String jsonTurno = "{\n" +
                "  \"fecha\": \"2024-12-20T14:00:00\",\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 999}\n" +
                "}";

        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));
        when(pacienteService.obtenerPaciente(999L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isNotFound())
                .andExpect(content().string("El paciente con ID 999 no existe"));
    }

    @Test
    void guardar_errorServicio_retornaBadRequest() throws Exception {
        String jsonTurno = "{\n" +
                "  \"fecha\": \"2024-12-20T14:00:00\",\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));
        when(pacienteService.obtenerPaciente(1L)).thenReturn(Optional.of(paciente));
        when(turnoService.guardarTurno(any(Turno.class))).thenReturn(null);

        mockMvc.perform(post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error al guardar el turno. Verifique los logs del servidor."));
    }

    @Test
    void actualizar_existe_retornaOk() throws Exception {
        when(turnoService.obtenerTurno(1L)).thenReturn(Optional.of(turno));
        when(odontologoService.obtenerOdontologo(1L)).thenReturn(Optional.of(odontologo));
        when(pacienteService.obtenerPaciente(1L)).thenReturn(Optional.of(paciente));

        String jsonTurno = "{\n" +
                "  \"id\": 1,\n" +
                "  \"fecha\": \"2024-12-25T15:00:00\",\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        mockMvc.perform(put("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void actualizar_noExiste_retornaNotFound() throws Exception {
        String jsonTurno = "{\n" +
                "  \"id\": 999,\n" +
                "  \"fecha\": \"2024-12-25T15:00:00\",\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        when(turnoService.obtenerTurno(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizar_sinFecha_retornaBadRequest() throws Exception {
        String jsonTurno = "{\n" +
                "  \"id\": 1,\n" +
                "  \"fecha\": null,\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        when(turnoService.obtenerTurno(1L)).thenReturn(Optional.of(turno));

        mockMvc.perform(put("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("La fecha es obligatoria"));
    }

    @Test
    void actualizar_sinId_retornaBadRequest() throws Exception {
        String jsonTurno = "{\n" +
                "  \"fecha\": \"2024-12-25T15:00:00\",\n" +
                "  \"odontologo\": {\"id\": 1},\n" +
                "  \"paciente\": {\"id\": 1}\n" +
                "}";

        mockMvc.perform(put("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonTurno))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El id del turno es obligatorio para la actualización"));
    }

    @Test
    void eliminar_existe_retornaOk() throws Exception {
        when(turnoService.obtenerTurno(1L)).thenReturn(Optional.of(turno));

        mockMvc.perform(delete("/turno/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Turno eliminado correctamente"));
    }

    @Test
    void eliminar_noExiste_retornaNotFound() throws Exception {
        when(turnoService.obtenerTurno(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/turno/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Turno no encontrado"));
    }
}
