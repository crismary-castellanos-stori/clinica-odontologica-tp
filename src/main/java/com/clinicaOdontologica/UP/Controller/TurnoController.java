package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.BadRequestException;
import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.Exceptions.ValidationException;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.service.OdontologoService;
import com.clinicaOdontologica.UP.service.PacienteService;
import com.clinicaOdontologica.UP.service.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/turno")
public class TurnoController {

    private final TurnoService turnoService;
    private final OdontologoService odontologoService;
    private final PacienteService pacienteService;

    @Autowired
    public TurnoController(TurnoService turnoService, OdontologoService odontologoService, PacienteService pacienteService) {
        this.turnoService = turnoService;
        this.odontologoService = odontologoService;
        this.pacienteService = pacienteService;
    }

    @GetMapping()
    public ResponseEntity<List<Turno>> buscarTodos(){
        return ResponseEntity.ok(turnoService.obtenerTurnos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Turno> buscarPorId(@PathVariable Long id){
        Turno turno = turnoService.obtenerTurno(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + id + " no encontrado"));
        return ResponseEntity.ok(turno);
    }

    @PostMapping()
    public ResponseEntity<Turno> guardar(@RequestBody Turno turno){
        validarDatosBasicos(turno);
        enriquecerTurnoConEntidadesPersistidas(turno);
        Turno turnoGuardado = turnoService.guardarTurno(turno);
        return ResponseEntity.status(HttpStatus.CREATED).body(turnoGuardado);
    }

    @PutMapping()
    public ResponseEntity<Turno> actualizar(@RequestBody Turno turno){
        if (turno.getId() == null) {
            throw new BadRequestException("El id del turno es obligatorio para la actualización");
        }

        turnoService.obtenerTurno(turno.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + turno.getId() + " no encontrado"));

        validarDatosBasicos(turno);
        enriquecerTurnoConEntidadesPersistidas(turno);

        turnoService.actualizarTurno(turno);
        return ResponseEntity.ok(turno);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        turnoService.obtenerTurno(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + id + " no encontrado"));

        turnoService.eliminarTurno(id);
        return ResponseEntity.ok("Turno eliminado correctamente");
    }

    private void validarDatosBasicos(Turno turno) {
        if(turno.getFecha() == null){
            throw new BadRequestException("La fecha es obligatoria");
        }
        if(turno.getFecha().isBefore(LocalDateTime.now())){
            throw new ValidationException("No se pueden crear turnos con fechas pasadas");
        }
        if(turno.getOdontologo() == null || turno.getOdontologo().getId() == null){
            throw new BadRequestException("El odontólogo es obligatorio y debe tener un ID");
        }
        if(turno.getPaciente() == null || turno.getPaciente().getId() == null){
            throw new BadRequestException("El paciente es obligatorio y debe tener un ID");
        }
    }

    private void enriquecerTurnoConEntidadesPersistidas(Turno turno) {
        Long odontologoId = turno.getOdontologo().getId();
        Odontologo odontologo = odontologoService.obtenerOdontologo(odontologoId)
                .orElseThrow(() -> new ResourceNotFoundException("El odontólogo con ID " + odontologoId + " no existe"));

        Long pacienteId = turno.getPaciente().getId();
        Paciente paciente = pacienteService.obtenerPaciente(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("El paciente con ID " + pacienteId + " no existe"));

        turno.setOdontologo(odontologo);
        turno.setPaciente(paciente);
    }
}
