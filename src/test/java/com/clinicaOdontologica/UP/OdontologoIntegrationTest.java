package com.clinicaOdontologica.UP;

import com.clinicaOdontologica.UP.dto.OdontologoRequestDTO;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.service.OdontologoService;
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

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class OdontologoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OdontologoService odontologoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Odontologo odontologo;

    private void cargaDatos() {
        long ts = System.currentTimeMillis();
        String matriculaUnica = "MAT-INT-" + ts;

        odontologo = new Odontologo("Sergio", "Conti", matriculaUnica);
        odontologo = odontologoService.guardarOdontologo(odontologo);
    }

    @Test
    public void listarOdontologos() throws Exception {
        cargaDatos();

        MvcResult respuesta = mockMvc.perform(MockMvcRequestBuilders.get("/odontologo")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        assertFalse(respuesta.getResponse().getContentAsString().isEmpty());
    }

    @Test
    public void buscarOdontologoPorId() throws Exception {
        cargaDatos();

        mockMvc.perform(MockMvcRequestBuilders.get("/odontologo/" + odontologo.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(odontologo.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombre").value("Sergio"));
    }

    @Test
    public void buscarOdontologoNoExiste() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/odontologo/99999")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("Odontólogo con id 99999 no encontrado"));
    }

    @Test
    public void crearOdontologo_valido() throws Exception {
        long ts = System.currentTimeMillis();
        String matriculaUnica = "MAT-NEW-" + ts;

        OdontologoRequestDTO nuevo = new OdontologoRequestDTO("Ana", "Lopez", matriculaUnica);

        mockMvc.perform(MockMvcRequestBuilders.post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.nombre").value("Ana"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.matricula").value(matriculaUnica));
    }

    @Test
    public void crearOdontologo_sinNombre() throws Exception {
        long ts = System.currentTimeMillis();
        String matriculaUnica = "MAT-SINNOMBRE-" + ts;
        OdontologoRequestDTO invalido = new OdontologoRequestDTO(null, "Perez", matriculaUnica);

        mockMvc.perform(MockMvcRequestBuilders.post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("El nombre es obligatorio"));
    }

    @Test
    public void crearOdontologo_sinMatricula() throws Exception {
        OdontologoRequestDTO invalido = new OdontologoRequestDTO("Ana", "Lopez", null);

        mockMvc.perform(MockMvcRequestBuilders.post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("La matrícula es obligatoria"));
    }

    @Test
    public void crearOdontologo_matriculaDuplicada() throws Exception {
        cargaDatos();

        OdontologoRequestDTO duplicado = new OdontologoRequestDTO("Otro", "Doctor", odontologo.getMatricula());

        mockMvc.perform(MockMvcRequestBuilders.post("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("Ya existe un odontólogo registrado con esa matrícula"));
    }

    @Test
    public void actualizarOdontologo_ok() throws Exception {
        cargaDatos();

        OdontologoRequestDTO odontologoDTO = new OdontologoRequestDTO(
                odontologo.getNombre(),
                "Conti Jr.",
                odontologo.getMatricula()
        );

        mockMvc.perform(MockMvcRequestBuilders.put("/odontologo?id=" + odontologo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odontologoDTO)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.apellido").value("Conti Jr."));
    }

    @Test
    public void actualizarOdontologo_sinId() throws Exception {
        long ts = System.currentTimeMillis();
        String matriculaUnica = "MAT-SINID-" + ts;
        OdontologoRequestDTO sinId = new OdontologoRequestDTO("Juan", "Perez", matriculaUnica);

        mockMvc.perform(MockMvcRequestBuilders.put("/odontologo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sinId)))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string("El id del odontólogo es obligatorio para la actualización. Envíelo como query parameter: ?id=1"));
    }

    @Test
    public void eliminarOdontologo_ok() throws Exception {
        cargaDatos();

        mockMvc.perform(MockMvcRequestBuilders.delete("/odontologo/" + odontologo.getId()))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("Odontólogo eliminado correctamente"));

        mockMvc.perform(MockMvcRequestBuilders.get("/odontologo/" + odontologo.getId()))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void eliminarOdontologo_noExiste() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/odontologo/99999"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().string("Odontólogo con id 99999 no encontrado"));
    }
}


