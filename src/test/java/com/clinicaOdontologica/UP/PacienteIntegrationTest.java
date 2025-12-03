package com.clinicaOdontologica.UP;

import com.clinicaOdontologica.UP.dto.DomicilioRequestDTO;
import com.clinicaOdontologica.UP.dto.PacienteRequestDTO;
import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.service.PacienteService;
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

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class PacienteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ObjectMapper objectMapper;

    private Paciente paciente;

    private void cargaDatos() {
        long ts = System.currentTimeMillis();
        String emailUnico = "paciente" + ts + "@test.com";

        Domicilio domicilio = new Domicilio("Siempre Viva", 742, "Springfield", "USA");
        paciente = new Paciente("Homero", "Simpson", 111111111,
                LocalDate.of(2025, 11, 13), domicilio, emailUnico);
        paciente = pacienteService.guardarPaciente(paciente);
    }

    @Test
    public void listarPacientes() throws Exception {
        cargaDatos();

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders.get("/paciente")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        assertFalse(respuesta.getResponse().getContentAsString().isEmpty());
    }

    @Test
    public void buscarPacientePorId() throws Exception {
        cargaDatos();

        mockMvc.perform(MockMvcRequestBuilders.get("/paciente/" + paciente.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(paciente.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombre").value("Homero"));
    }

    @Test
    public void buscarPacienteNoExiste() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/paciente/99999")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("Paciente con id 99999 no encontrado"));
    }

    @Test
    public void crearPaciente_valido() throws Exception {
        long ts = System.currentTimeMillis();
        String emailUnico = "marge" + ts + "@test.com";

        DomicilioRequestDTO domicilioDTO = new DomicilioRequestDTO("Calle Falsa", 123, "CABA", "Buenos Aires");
        PacienteRequestDTO nuevo = new PacienteRequestDTO("Marge", "Simpson", 222222222,
                LocalDate.of(2024, 5, 1), domicilioDTO, emailUnico);

        mockMvc.perform(MockMvcRequestBuilders.post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombre").value("Marge"));
    }

    @Test
    public void crearPaciente_sinNombre() throws Exception {
        long ts = System.currentTimeMillis();
        String emailUnico = "noname" + ts + "@test.com";
        DomicilioRequestDTO domicilioDTO = new DomicilioRequestDTO("Calle Falsa", 456, "CABA", "Buenos Aires");
        PacienteRequestDTO invalido = new PacienteRequestDTO(null, "Perez", 333333333,
                LocalDate.of(2024, 1, 1), domicilioDTO, emailUnico);

        mockMvc.perform(MockMvcRequestBuilders.post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("El nombre es obligatorio"));
    }

    @Test
    public void crearPaciente_emailDuplicado() throws Exception {
        cargaDatos();

        // Reutilizamos mismo email del paciente cargado
        DomicilioRequestDTO domicilioDTO = new DomicilioRequestDTO("Otra Calle", 999, "CABA", "Buenos Aires");
        PacienteRequestDTO duplicado = new PacienteRequestDTO("Otro", "Paciente", 444444444,
                LocalDate.of(2024, 2, 2), domicilioDTO, paciente.getEmail());

        mockMvc.perform(MockMvcRequestBuilders.post("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("Ya existe un paciente registrado con ese email"));
    }

    @Test
    public void actualizarPaciente_ok() throws Exception {
        cargaDatos();

        DomicilioRequestDTO domicilioDTO = new DomicilioRequestDTO(
                paciente.getDomicilio().getCalle(),
                paciente.getDomicilio().getNumero(),
                paciente.getDomicilio().getLocalidad(),
                paciente.getDomicilio().getProvincia()
        );
        PacienteRequestDTO pacienteDTO = new PacienteRequestDTO(
                "Homero J.",
                paciente.getApellido(),
                paciente.getNumeroContacto(),
                paciente.getFechaIngreso(),
                domicilioDTO,
                paciente.getEmail()
        );

        mockMvc.perform(MockMvcRequestBuilders.put("/paciente?id=" + paciente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pacienteDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombre").value("Homero J."));
    }

    @Test
    public void actualizarPaciente_sinId() throws Exception {
        long ts = System.currentTimeMillis();
        String emailUnico = "sinid" + ts + "@test.com";
        DomicilioRequestDTO domicilioDTO = new DomicilioRequestDTO("Calle Falsa", 555, "CABA", "Buenos Aires");
        PacienteRequestDTO sinId = new PacienteRequestDTO("Lisa", "Simpson", 555555555,
                LocalDate.of(2024, 3, 3), domicilioDTO, emailUnico);

        mockMvc.perform(MockMvcRequestBuilders.put("/paciente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sinId)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("El id del paciente es obligatorio para la actualización. Envíelo como query parameter: ?id=1"));
    }

    @Test
    public void eliminarPaciente_ok() throws Exception {
        cargaDatos();

        mockMvc.perform(MockMvcRequestBuilders.delete("/paciente/" + paciente.getId()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("Paciente eliminado correctamente"));

        mockMvc.perform(MockMvcRequestBuilders.get("/paciente/" + paciente.getId()))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void eliminarPaciente_noExiste() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/paciente/99999"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("Paciente con id 99999 no encontrado"));
    }
}