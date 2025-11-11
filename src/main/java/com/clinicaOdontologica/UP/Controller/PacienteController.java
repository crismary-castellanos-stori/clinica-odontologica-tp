package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/paciente")
public class PacienteController {

    private final PacienteService pacienteService;

    @Autowired //Lo inyecta cuando lo necesita
    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping()
    public ResponseEntity<List<Paciente>> buscarTodos(){
        return ResponseEntity.ok(pacienteService.obtenerPaciente());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> buscarPorId(@PathVariable Long id){
        Optional<Paciente> pacienteBuscado = pacienteService.obtenerPaciente(id);
        return pacienteBuscado.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Optional<Paciente>> buscarPorEmail(@PathVariable String email) throws ResourceNotFoundException {
        Optional<Paciente> pacienteBuscado = pacienteService.obtenerPacienteByEmail(email);

        if(pacienteBuscado.isPresent()){
            return ResponseEntity.ok(pacienteBuscado);
        }
        else{
            throw new ResourceNotFoundException("Paciente no encontrado");
        }
    }

    @PostMapping()
    public ResponseEntity<?> guardar(@RequestBody Paciente paciente){
        try {
            // Validaciones básicas
            if(paciente.getNombre() == null || paciente.getNombre().trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El nombre es obligatorio");
            }
            if(paciente.getApellido() == null || paciente.getApellido().trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El apellido es obligatorio");
            }
            if(paciente.getEmail() == null || paciente.getEmail().trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El email es obligatorio");
            }
            Optional<Paciente> existente = pacienteService.obtenerPacienteByEmail(paciente.getEmail());
            if (existente.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Ya existe un paciente registrado con ese email");
            }
            if(paciente.getFechaIngreso() == null){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La fecha de ingreso es obligatoria");
            }
            if(paciente.getNumeroContacto() == null){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El número de contacto es obligatorio");
            }

            Paciente pacienteGuardado = pacienteService.guardarPaciente(paciente);

            if(pacienteGuardado != null){
                return ResponseEntity.status(HttpStatus.CREATED).body(pacienteGuardado);
            }
            else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error al guardar el paciente. Verifique los logs del servidor.");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PutMapping()
    public ResponseEntity<Object> actualizar(@RequestBody Paciente paciente){
        if (paciente.getId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El id del paciente es obligatorio para la actualización");
        }

        Optional<Paciente> pacienteBuscado = pacienteService.obtenerPaciente(paciente.getId());
        if(pacienteBuscado.isPresent()){
            try {
                pacienteService.actualizarPaciente(paciente);
                return ResponseEntity.ok(paciente);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        Optional<Paciente> pacienteBuscado = pacienteService.obtenerPaciente(id);
        if(pacienteBuscado.isPresent()){
            pacienteService.eliminarPaciente(id);
            return ResponseEntity.ok("Paciente eliminado correctamente");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Paciente no encontrado");
        }
    }
}
