package com.clinicaOdontologica.UP;

import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.service.OdontologoService;
import com.clinicaOdontologica.UP.service.PacienteService;
import com.clinicaOdontologica.UP.service.TurnoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TurnoServiceTest {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private OdontologoService odontologoService;

    @Autowired
    private PacienteService pacienteService;

    private Odontologo crearOdontologo(String matricula) {
        return new Odontologo("Ana", "Lopez", matricula);
    }

    private Paciente crearPaciente(String email) {
        Domicilio domicilio = new Domicilio("Mitre", 100, "CABA", "Buenos Aires");
        return new Paciente("Lisa", "Simpson", 11111, LocalDate.now(), domicilio, email);
    }

    private Turno crearTurno(Odontologo odontologo, Paciente paciente, LocalDateTime fecha) {
        return new Turno(fecha, odontologo, paciente);
    }

    @Test
    void guardar_turnoValido_asignaId() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST1"));
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test1@example.com"));
        Turno turno = crearTurno(odontologo, paciente, LocalDateTime.now().plusDays(1));

        Turno guardado = turnoService.guardarTurno(turno);

        assertNotNull(guardado.getId());
        assertEquals(odontologo.getId(), guardado.getOdontologo().getId());
        assertEquals(paciente.getId(), guardado.getPaciente().getId());
    }

    @Test
    void obtenerPorId_existe_retornaTurno() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST2"));
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test2@example.com"));
        Turno turno = turnoService.guardarTurno(crearTurno(odontologo, paciente, LocalDateTime.now().plusDays(1)));

        Optional<Turno> resultado = turnoService.obtenerTurno(turno.getId());

        assertTrue(resultado.isPresent());
        assertEquals(turno.getId(), resultado.get().getId());
        assertEquals(odontologo.getId(), resultado.get().getOdontologo().getId());
        assertEquals(paciente.getId(), resultado.get().getPaciente().getId());
    }

    @Test
    void obtenerPorId_noExiste_devuelveOptionalVacio() {
        Optional<Turno> resultado = turnoService.obtenerTurno(999999L);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void actualizar_cambiaFecha_y_persiste() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST3"));
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test3@example.com"));
        Turno turno = turnoService.guardarTurno(crearTurno(odontologo, paciente, LocalDateTime.now().plusDays(1)));
        
        LocalDateTime nuevaFecha = LocalDateTime.now().plusDays(2);
        turno.setFecha(nuevaFecha);

        turnoService.actualizarTurno(turno);

        Optional<Turno> actualizado = turnoService.obtenerTurno(turno.getId());
        assertTrue(actualizado.isPresent());
        assertEquals(nuevaFecha.toLocalDate(), actualizado.get().getFecha().toLocalDate());
    }

    @Test
    void eliminar_existe_eliminaCorrectamente() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST4"));
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test4@example.com"));
        Turno turno = turnoService.guardarTurno(crearTurno(odontologo, paciente, LocalDateTime.now().plusDays(1)));

        turnoService.eliminarTurno(turno.getId());

        Optional<Turno> eliminado = turnoService.obtenerTurno(turno.getId());
        assertTrue(eliminado.isEmpty());
    }

    @Test
    void eliminar_inexistente_noLanzaExcepcion() {
        assertDoesNotThrow(() -> turnoService.eliminarTurno(999999L));
    }

    @Test
    void listar_incluyeNuevoTurno() {
        int base = turnoService.obtenerTurnos().size();

        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST5"));
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test5@example.com"));
        turnoService.guardarTurno(crearTurno(odontologo, paciente, LocalDateTime.now().plusDays(1)));

        assertEquals(base + 1, turnoService.obtenerTurnos().size());
    }

    @Test
    void obtenerTurnosPorPaciente_retornaTurnosDelPaciente() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST6"));
        Paciente paciente1 = pacienteService.guardarPaciente(crearPaciente("test6a@example.com"));
        Paciente paciente2 = pacienteService.guardarPaciente(crearPaciente("test6b@example.com"));

        Turno turno1 = turnoService.guardarTurno(crearTurno(odontologo, paciente1, LocalDateTime.now().plusDays(1)));
        Turno turno2 = turnoService.guardarTurno(crearTurno(odontologo, paciente1, LocalDateTime.now().plusDays(2)));
        turnoService.guardarTurno(crearTurno(odontologo, paciente2, LocalDateTime.now().plusDays(3)));

        List<Turno> turnosPaciente1 = turnoService.obtenerTurnosPorPaciente(paciente1.getId());

        assertEquals(2, turnosPaciente1.size());
        assertTrue(turnosPaciente1.stream().anyMatch(t -> t.getId().equals(turno1.getId())));
        assertTrue(turnosPaciente1.stream().anyMatch(t -> t.getId().equals(turno2.getId())));
    }

    @Test
    void obtenerTurnosPorOdontologo_retornaTurnosDelOdontologo() {
        Odontologo odontologo1 = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST7A"));
        Odontologo odontologo2 = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST7B"));
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test7@example.com"));

        Turno turno1 = turnoService.guardarTurno(crearTurno(odontologo1, paciente, LocalDateTime.now().plusDays(1)));
        Turno turno2 = turnoService.guardarTurno(crearTurno(odontologo1, paciente, LocalDateTime.now().plusDays(2)));
        turnoService.guardarTurno(crearTurno(odontologo2, paciente, LocalDateTime.now().plusDays(3)));

        List<Turno> turnosOdontologo1 = turnoService.obtenerTurnosPorOdontologo(odontologo1.getId());

        assertEquals(2, turnosOdontologo1.size());
        assertTrue(turnosOdontologo1.stream().anyMatch(t -> t.getId().equals(turno1.getId())));
        assertTrue(turnosOdontologo1.stream().anyMatch(t -> t.getId().equals(turno2.getId())));
    }

    @Test
    void obtenerTurnosPorPaciente_pacienteSinTurnos_retornaListaVacia() {
        Paciente paciente = pacienteService.guardarPaciente(crearPaciente("test8@example.com"));
        assertNotNull(paciente.getId());

        List<Turno> turnos = turnoService.obtenerTurnosPorPaciente(paciente.getId());

        assertTrue(turnos.isEmpty());
    }

    @Test
    void obtenerTurnosPorOdontologo_odontologoSinTurnos_retornaListaVacia() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-TEST9"));
        assertNotNull(odontologo.getId());

        List<Turno> turnos = turnoService.obtenerTurnosPorOdontologo(odontologo.getId());

        assertTrue(turnos.isEmpty());
    }
}

