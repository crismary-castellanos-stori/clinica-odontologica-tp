package com.clinicaOdontologica.UP;

import com.clinicaOdontologica.UP.dto.TurnoRequestDTO;
import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.service.OdontologoService;
import com.clinicaOdontologica.UP.service.PacienteService;
import com.clinicaOdontologica.UP.service.TurnoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class TurnoIntegrationTest {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private OdontologoService odontologoService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Odontologo odontologo;
    private Paciente paciente;
    private Turno turno;

    public void cargaDatos() {
        // Generar datos únicos usando timestamp para evitar conflictos
        long timestamp = System.currentTimeMillis();
        String emailUnico = "jorgeagustinpereyra" + timestamp + "@gmail.com";
        String matriculaUnica = "12345-" + timestamp;
        
        // Crear paciente
        Domicilio domicilio = new Domicilio("Siempre Viva", 123, "Springfield", "Argentina");
        paciente = new Paciente("Jorgito", "Pereyra", 111111111, 
                LocalDate.of(2025, 11, 13), domicilio, emailUnico);
        paciente = pacienteService.guardarPaciente(paciente);

        // Crear odontólogo
        odontologo = new Odontologo("Sergio", "Conti", matriculaUnica);
        odontologo = odontologoService.guardarOdontologo(odontologo);

        // Crear turno
        LocalDateTime fechaTurno = LocalDateTime.of(2025, 12, 25, 10, 30);
        turno = new Turno(fechaTurno, odontologo, paciente);
        turno = turnoService.guardarTurno(turno);
    }

    @Test
    public void listarTurnos() throws Exception {
        cargaDatos();

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders.get("/turno")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        assertFalse(respuesta.getResponse().getContentAsString().isEmpty());
    }

    @Test
    public void buscarTurnoPorId() throws Exception {
        cargaDatos();

        mockMvc.perform(MockMvcRequestBuilders.get("/turno/" + turno.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(turno.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.odontologo.id").value(odontologo.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paciente.id").value(paciente.getId()));
    }

    @Test
    public void crearTurno() throws Exception {
        // Preparar datos
        Domicilio domicilio = new Domicilio("Calle Falsa", 456, "CABA", "Buenos Aires");
        Paciente pacienteNuevo = new Paciente("María", "González", 1234567890,
                LocalDate.of(1990, 5, 15), domicilio, "maria.gonzalez@test.com");
        pacienteNuevo = pacienteService.guardarPaciente(pacienteNuevo);

        Odontologo odontologoNuevo = new Odontologo("Dr. Ana", "Martínez", "MAT-001");
        odontologoNuevo = odontologoService.guardarOdontologo(odontologoNuevo);

        // Crear turno a través del endpoint
        LocalDateTime fechaFutura = LocalDateTime.now().plusDays(1).plusHours(2);
        TurnoRequestDTO turnoRequest = new TurnoRequestDTO();
        turnoRequest.setFecha(fechaFutura);
        turnoRequest.setOdontologoId(odontologoNuevo.getId());
        turnoRequest.setPacienteId(pacienteNuevo.getId());

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders.post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnoRequest)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.odontologo.id").value(odontologoNuevo.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.paciente.id").value(pacienteNuevo.getId()))
                .andReturn();

        assertFalse(respuesta.getResponse().getContentAsString().isEmpty());
    }

    @Test
    public void actualizarTurno() throws Exception {
        cargaDatos();

        LocalDateTime nuevaFecha = LocalDateTime.now().plusDays(5).plusHours(3);
        TurnoRequestDTO turnoUpdate = new TurnoRequestDTO();
        turnoUpdate.setId(turno.getId());
        turnoUpdate.setFecha(nuevaFecha);
        turnoUpdate.setOdontologoId(odontologo.getId());
        turnoUpdate.setPacienteId(paciente.getId());

        mockMvc.perform(MockMvcRequestBuilders.put("/turno?id=" + turno.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnoUpdate)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(turno.getId()));
    }

    @Test
    public void eliminarTurno() throws Exception {
        cargaDatos();

        mockMvc.perform(MockMvcRequestBuilders.delete("/turno/" + turno.getId()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("Turno eliminado correctamente"));

        mockMvc.perform(MockMvcRequestBuilders.get("/turno/" + turno.getId()))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void buscarTurnoNoExiste() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/turno/99999")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("Turno con id 99999 no encontrado"));
    }

    @Test
    public void crearTurnoFechaPasada() throws Exception {
        Domicilio domicilio = new Domicilio("Calle Falsa", 789, "CABA", "Buenos Aires");
        Paciente pacienteNuevo = new Paciente("Carlos", "Rodríguez", 9876543,
                LocalDate.of(1985, 3, 20), domicilio, "carlos.rodriguez@test.com");
        pacienteNuevo = pacienteService.guardarPaciente(pacienteNuevo);

        Odontologo odontologoNuevo = new Odontologo("Dr. Luis", "Fernández", "MAT-002");
        odontologoNuevo = odontologoService.guardarOdontologo(odontologoNuevo);

        LocalDateTime fechaPasada = LocalDateTime.now().minusDays(1);
        TurnoRequestDTO turnoRequest = new TurnoRequestDTO();
        turnoRequest.setFecha(fechaPasada);
        turnoRequest.setOdontologoId(odontologoNuevo.getId());
        turnoRequest.setPacienteId(pacienteNuevo.getId());

        mockMvc.perform(MockMvcRequestBuilders.post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnoRequest)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("Error de validación: No se pueden crear turnos con fechas pasadas"));
    }

    @Test
    public void crearTurnoSinFecha() throws Exception {
        cargaDatos();

        TurnoRequestDTO turnoRequest = new TurnoRequestDTO();
        turnoRequest.setFecha(null);
        turnoRequest.setOdontologoId(odontologo.getId());
        turnoRequest.setPacienteId(paciente.getId());

        mockMvc.perform(MockMvcRequestBuilders.post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnoRequest)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("La fecha es obligatoria"));
    }

    @Test
    public void crearTurnoOdontologoNoExiste() throws Exception {
        cargaDatos();

        LocalDateTime fechaFutura = LocalDateTime.now().plusDays(1).plusHours(2);
        TurnoRequestDTO turnoRequest = new TurnoRequestDTO();
        turnoRequest.setFecha(fechaFutura);
        turnoRequest.setOdontologoId(99999L);
        turnoRequest.setPacienteId(paciente.getId());

        mockMvc.perform(MockMvcRequestBuilders.post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnoRequest)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("El odontólogo con ID 99999 no existe"));
    }

    @Test
    public void crearTurnoPacienteNoExiste() throws Exception {
        cargaDatos();

        LocalDateTime fechaFutura = LocalDateTime.now().plusDays(1).plusHours(2);
        TurnoRequestDTO turnoRequest = new TurnoRequestDTO();
        turnoRequest.setFecha(fechaFutura);
        turnoRequest.setOdontologoId(odontologo.getId());
        turnoRequest.setPacienteId(99999L);

        mockMvc.perform(MockMvcRequestBuilders.post("/turno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnoRequest)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("El paciente con ID 99999 no existe"));
    }
}
