package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.BadRequestException;
import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.Exceptions.ResourceConflictException;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.service.OdontologoService;
import com.clinicaOdontologica.UP.service.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/odontologo")
public class OdontologoController {

    private final OdontologoService odontologoService;
    private final TurnoService turnoService;

    @Autowired
    public OdontologoController(OdontologoService odontologoService, TurnoService turnoService) {
        this.odontologoService = odontologoService;
        this.turnoService = turnoService;
    }

    @GetMapping()
    public ResponseEntity<List<Odontologo>> buscarTodos(){
        return ResponseEntity.ok(odontologoService.obtenerOdontologos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Odontologo> buscarPorId(@PathVariable Long id){
        Odontologo odontologo = odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));
        return ResponseEntity.ok(odontologo);
    }

    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<Odontologo> buscarPorMatricula(@PathVariable String matricula){
        Odontologo odontologo = odontologoService.obtenerOdontologoPorMatricula(matricula)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con matrícula " + matricula + " no encontrado"));
        return ResponseEntity.ok(odontologo);
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<Map<String, Object>> buscarDetalleConTurnos(@PathVariable Long id){
        Odontologo odontologo = odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));
        
        List<Turno> turnos = turnoService.obtenerTurnosPorOdontologo(id);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("odontologo", odontologo);
        respuesta.put("turnos", turnos);
        respuesta.put("cantidadTurnos", turnos.size());
        
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}/turnos")
    public ResponseEntity<List<Turno>> obtenerTurnosDelOdontologo(@PathVariable Long id){
        odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));
        
        List<Turno> turnos = turnoService.obtenerTurnosPorOdontologo(id);
        return ResponseEntity.ok(turnos);
    }

    @PostMapping()
    public ResponseEntity<Odontologo> guardar(@RequestBody Odontologo odontologo){
        validarCamposObligatorios(odontologo);
        asegurarMatriculaDisponible(odontologo.getMatricula());
        Odontologo odontologoGuardado = odontologoService.guardarOdontologo(odontologo);
        return ResponseEntity.status(HttpStatus.CREATED).body(odontologoGuardado);
    }

    @PutMapping()
    public ResponseEntity<Odontologo> actualizar(@RequestBody Odontologo odontologo){
        if (odontologo.getId() == null) {
            throw new BadRequestException("El id del odontólogo es obligatorio para la actualización");
        }

        odontologoService.obtenerOdontologo(odontologo.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + odontologo.getId() + " no encontrado"));

        validarCamposObligatorios(odontologo);
        asegurarMatriculaDisponibleParaActualizacion(odontologo);

        odontologoService.actualizarOdontologo(odontologo);
        return ResponseEntity.ok(odontologo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));

        odontologoService.eliminarOdontologo(id);
        return ResponseEntity.ok("Odontólogo eliminado correctamente");
    }

    private void validarCamposObligatorios(Odontologo odontologo) {
        if(odontologo.getNombre() == null || odontologo.getNombre().trim().isEmpty()){
            throw new BadRequestException("El nombre es obligatorio");
        }
        if(odontologo.getApellido() == null || odontologo.getApellido().trim().isEmpty()){
            throw new BadRequestException("El apellido es obligatorio");
        }
        if(odontologo.getMatricula() == null || odontologo.getMatricula().trim().isEmpty()){
            throw new BadRequestException("La matrícula es obligatoria");
        }
    }

    private void asegurarMatriculaDisponible(String matricula) {
        odontologoService.obtenerOdontologoPorMatricula(matricula)
                .ifPresent(existing -> {
                    throw new ResourceConflictException("Ya existe un odontólogo registrado con esa matrícula");
                });
    }

    private void asegurarMatriculaDisponibleParaActualizacion(Odontologo odontologo) {
        odontologoService.obtenerOdontologoPorMatricula(odontologo.getMatricula())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(odontologo.getId())) {
                        throw new ResourceConflictException("Ya existe un odontólogo registrado con esa matrícula");
                    }
                });
    }
}
