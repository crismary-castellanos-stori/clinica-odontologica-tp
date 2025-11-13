package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.BadRequestException;
import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.Exceptions.ResourceConflictException;
import com.clinicaOdontologica.UP.Exceptions.ValidationException;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.service.PacienteService;
import com.clinicaOdontologica.UP.service.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/paciente")
public class PacienteController {

    private final PacienteService pacienteService;
    private final TurnoService turnoService;

    @Autowired //Lo inyecta cuando lo necesita
    public PacienteController(PacienteService pacienteService, TurnoService turnoService) {
        this.pacienteService = pacienteService;
        this.turnoService = turnoService;
    }

    @GetMapping()
    public ResponseEntity<List<Paciente>> buscarTodos(){
        return ResponseEntity.ok(pacienteService.obtenerPaciente());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> buscarPorId(@PathVariable Long id){
        Paciente paciente = pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));
        return ResponseEntity.ok(paciente);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Paciente> buscarPorEmail(@PathVariable String email) {
        Paciente paciente = pacienteService.obtenerPacienteByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con email " + email + " no encontrado"));
        return ResponseEntity.ok(paciente);
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<Map<String, Object>> buscarDetalleConTurnos(@PathVariable Long id){
        Paciente paciente = pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));
        
        List<Turno> turnos = turnoService.obtenerTurnosPorPaciente(id);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("paciente", paciente);
        respuesta.put("turnos", turnos);
        respuesta.put("cantidadTurnos", turnos.size());
        
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}/turnos")
    public ResponseEntity<List<Turno>> obtenerTurnosDelPaciente(@PathVariable Long id){
        pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));
        
        List<Turno> turnos = turnoService.obtenerTurnosPorPaciente(id);
        return ResponseEntity.ok(turnos);
    }

    @PostMapping()
    public ResponseEntity<Paciente> guardar(@RequestBody Paciente paciente){
        validarCamposObligatorios(paciente);
        validarEmailDisponible(paciente.getEmail());
        Paciente pacienteGuardado = pacienteService.guardarPaciente(paciente);
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteGuardado);
    }

    @PutMapping()
    public ResponseEntity<Paciente> actualizar(@RequestBody Paciente paciente){
        if (paciente.getId() == null) {
            throw new BadRequestException("El id del paciente es obligatorio para la actualización");
        }

        pacienteService.obtenerPaciente(paciente.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + paciente.getId() + " no encontrado"));

        validarCamposObligatorios(paciente);
        validarEmailDisponibleParaActualizacion(paciente);

        pacienteService.actualizarPaciente(paciente);
        return ResponseEntity.ok(paciente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));

        pacienteService.eliminarPaciente(id);
        return ResponseEntity.ok("Paciente eliminado correctamente");
    }

    private void validarCamposObligatorios(Paciente paciente) {
        if(paciente.getNombre() == null || paciente.getNombre().trim().isEmpty()){
            throw new BadRequestException("El nombre es obligatorio");
        }
        if(paciente.getApellido() == null || paciente.getApellido().trim().isEmpty()){
            throw new BadRequestException("El apellido es obligatorio");
        }
        if(paciente.getEmail() == null || paciente.getEmail().trim().isEmpty()){
            throw new BadRequestException("El email es obligatorio");
        }
        if(!validarFormatoEmail(paciente.getEmail())){
            throw new ValidationException("El formato del email no es válido");
        }
        if(paciente.getFechaIngreso() == null){
            throw new BadRequestException("La fecha de ingreso es obligatoria");
        }
        if(paciente.getNumeroContacto() == null){
            throw new BadRequestException("El número de contacto es obligatorio");
        }
        if(paciente.getDomicilio() == null){
            throw new BadRequestException("El domicilio es obligatorio");
        }
    }

    private boolean validarFormatoEmail(String email) {
        if(email == null || email.trim().isEmpty()) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private void validarEmailDisponible(String email) {
        pacienteService.obtenerPacienteByEmail(email)
                .ifPresent(existing -> {
                    throw new ResourceConflictException("Ya existe un paciente registrado con ese email");
                });
    }

    private void validarEmailDisponibleParaActualizacion(Paciente paciente) {
        pacienteService.obtenerPacienteByEmail(paciente.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(paciente.getId())) {
                        throw new ResourceConflictException("Ya existe un paciente registrado con ese email");
                    }
                });
    }
}
