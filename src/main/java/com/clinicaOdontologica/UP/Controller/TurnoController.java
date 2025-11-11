package com.clinicaOdontologica.UP.Controller;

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

import java.util.List;
import java.util.Optional;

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
        Optional<Turno> turnoBuscado = turnoService.obtenerTurno(id);
        return turnoBuscado.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping()
    public ResponseEntity<?> guardar(@RequestBody Turno turno){
        try {
            // Validaciones básicas
            if(turno.getFecha() == null){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La fecha es obligatoria");
            }
            if(turno.getOdontologo() == null || turno.getOdontologo().getId() == null){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El odontólogo es obligatorio y debe tener un ID");
            }
            if(turno.getPaciente() == null || turno.getPaciente().getId() == null){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El paciente es obligatorio y debe tener un ID");
            }

            // Verificar que el odontólogo existe
            Optional<Odontologo> odontologo = odontologoService.obtenerOdontologo(turno.getOdontologo().getId());
            if(odontologo.isEmpty()){
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("El odontólogo con ID " + turno.getOdontologo().getId() + " no existe");
            }

            // Verificar que el paciente existe
            Optional<Paciente> paciente = pacienteService.obtenerPaciente(turno.getPaciente().getId());
            if(paciente.isEmpty()){
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("El paciente con ID " + turno.getPaciente().getId() + " no existe");
            }

            // Asignar los objetos completos al turno
            turno.setOdontologo(odontologo.get());
            turno.setPaciente(paciente.get());

            Turno turnoGuardado = turnoService.guardarTurno(turno);
            if(turnoGuardado != null){
                return ResponseEntity.status(HttpStatus.CREATED).body(turnoGuardado);
            }
            else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error al guardar el turno. Verifique los logs del servidor.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @PutMapping()
    public ResponseEntity<Object> actualizar(@RequestBody Turno turno){
        try {
            if (turno.getId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El id del turno es obligatorio para la actualización");
            }

            Optional<Turno> turnoBuscado = turnoService.obtenerTurno(turno.getId());
            if(turnoBuscado.isPresent()){
                // Validaciones básicas
                if(turno.getFecha() == null){
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La fecha es obligatoria");
                }
                if(turno.getOdontologo() == null || turno.getOdontologo().getId() == null){
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El odontólogo es obligatorio y debe tener un ID");
                }
                if(turno.getPaciente() == null || turno.getPaciente().getId() == null){
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El paciente es obligatorio y debe tener un ID");
                }

                // Verificar que el odontólogo existe
                Optional<Odontologo> odontologo = odontologoService.obtenerOdontologo(turno.getOdontologo().getId());
                if(odontologo.isEmpty()){
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("El odontólogo con ID " + turno.getOdontologo().getId() + " no existe");
                }

                // Verificar que el paciente existe
                Optional<Paciente> paciente = pacienteService.obtenerPaciente(turno.getPaciente().getId());
                if(paciente.isEmpty()){
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("El paciente con ID " + turno.getPaciente().getId() + " no existe");
                }

                // Asignar los objetos completos al turno
                turno.setOdontologo(odontologo.get());
                turno.setPaciente(paciente.get());

                turnoService.actualizarTurno(turno);
                return ResponseEntity.ok(turno);
            }
            else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        Optional<Turno> turnoBuscado = turnoService.obtenerTurno(id);
        if(turnoBuscado.isPresent()){
            turnoService.eliminarTurno(id);
            return ResponseEntity.ok("Turno eliminado correctamente");
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Turno no encontrado");
        }
    }
}
