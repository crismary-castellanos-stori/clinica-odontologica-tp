package com.clinicaOdontologica.UP;

import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.service.PacienteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class PacienteTestService {

    @Autowired
    private PacienteService pacienteService;

    private Paciente crearPaciente(String email) {
        Domicilio domicilio = new Domicilio("Mitre", 100, "CABA", "Buenos Aires");
        return new Paciente("Lisa", "Simpson", 11111, LocalDate.now(), domicilio, email);
    }

    @Test
    void guardar_conDomicilioNuevo_asignaIds() {
        Paciente paciente = crearPaciente("lisa@fox.com");

        Paciente guardado = pacienteService.guardarPaciente(paciente);

        assertNotNull(guardado.getId());
        assertNotNull(guardado.getDomicilio());
        assertNotNull(guardado.getDomicilio().getId());
    }

    @Test
    void actualizar_cambiaDomicilio_y_se_persiste() {
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("maggie@fox.com"));
        paciente.getDomicilio().setProvincia("Estados Unidos");

        pacienteService.actualizarPaciente(paciente);

        Optional<Paciente> actualizado = pacienteService.obtenerPaciente(paciente.getId());
        assertTrue(actualizado.isPresent());
        assertEquals("Estados Unidos", actualizado.get().getDomicilio().getProvincia());
    }

    @Test
    void obtenerPacienteByEmail_noExiste_devuelveOptionalVacio() {
        Optional<Paciente> resultado = pacienteService.obtenerPacienteByEmail("noexiste@mail.com");
        assertTrue(resultado.isEmpty());
    }

    @Test
    void eliminar_inexistente_noLanzaExcepcion() {
        assertDoesNotThrow(() -> pacienteService.eliminarPaciente(999999L));
    }

    @Test
    void guardar_conEmailDuplicado_fallaPorRestriccion() {
        Paciente paciente1 = pacienteService.guardarPaciente(crearPaciente("bart@fox.com"));
        assertNotNull(paciente1.getId());

        Paciente duplicado = crearPaciente("bart@fox.com");

        assertThrows(com.clinicaOdontologica.UP.Exceptions.ResourceConflictException.class, () -> pacienteService.guardarPaciente(duplicado));
    }

    @Test
    void listar_incluyeNuevoPaciente() {
        int antes = pacienteService.obtenerPaciente().size();
        pacienteService.guardarPaciente(crearPaciente("milhouse@fox.com"));

        assertEquals(antes + 1, pacienteService.obtenerPaciente().size());
    }
}
