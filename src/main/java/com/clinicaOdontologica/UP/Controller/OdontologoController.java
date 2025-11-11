package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.service.OdontologoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/odontologo")
public class OdontologoController {

    private final OdontologoService odontologoService;

    @Autowired
    public OdontologoController(OdontologoService odontologoService) {
        this.odontologoService = odontologoService;
    }

    @GetMapping()
    public ResponseEntity<List<Odontologo>> buscarTodos(){
        return ResponseEntity.ok(odontologoService.obtenerOdontologos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Odontologo> buscarPorId(@PathVariable Long id){
        Optional<Odontologo> odontologoBuscado = odontologoService.obtenerOdontologo(id);
        return odontologoBuscado.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<Odontologo> buscarPorMatricula(@PathVariable String matricula){
        Optional<Odontologo> odontologoBuscado = odontologoService.obtenerOdontologoPorMatricula(matricula);
        return odontologoBuscado.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping()
    public ResponseEntity<?> guardar(@RequestBody Odontologo odontologo){
        try {
            // Validaciones básicas
            if(odontologo.getNombre() == null || odontologo.getNombre().trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El nombre es obligatorio");
            }
            if(odontologo.getApellido() == null || odontologo.getApellido().trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El apellido es obligatorio");
            }
            if(odontologo.getMatricula() == null || odontologo.getMatricula().trim().isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La matrícula es obligatoria");
            }

            Optional<Odontologo> existente = odontologoService.obtenerOdontologoPorMatricula(odontologo.getMatricula());
            if (existente.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Ya existe un odontólogo registrado con esa matrícula");
            }

            Odontologo odontologoGuardado = odontologoService.guardarOdontologo(odontologo);
            if(odontologoGuardado != null){
                return ResponseEntity.status(HttpStatus.CREATED).body(odontologoGuardado);
            }
            else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error al guardar el odontólogo. Verifique los logs del servidor.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    @PutMapping()
    public ResponseEntity<Object> actualizar(@RequestBody Odontologo odontologo){
        try {
            if (odontologo.getId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El id del odontólogo es obligatorio para la actualización");
            }

            Optional<Odontologo> odontologoBuscado = odontologoService.obtenerOdontologo(odontologo.getId());
            if(odontologoBuscado.isPresent()){
                // Validaciones básicas
                if(odontologo.getNombre() == null || odontologo.getNombre().trim().isEmpty()){
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El nombre es obligatorio");
                }
                if(odontologo.getApellido() == null || odontologo.getApellido().trim().isEmpty()){
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("El apellido es obligatorio");
                }
                if(odontologo.getMatricula() == null || odontologo.getMatricula().trim().isEmpty()){
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("La matrícula es obligatoria");
                }

                Optional<Odontologo> existente = odontologoService.obtenerOdontologoPorMatricula(odontologo.getMatricula());
                if (existente.isPresent() && !existente.get().getId().equals(odontologo.getId())) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Ya existe un odontólogo registrado con esa matrícula");
                }

                odontologoService.actualizarOdontologo(odontologo);
                return ResponseEntity.ok(odontologo);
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
        Optional<Odontologo> odontologoBuscado = odontologoService.obtenerOdontologo(id);
        if(odontologoBuscado.isPresent()){
            odontologoService.eliminarOdontologo(id);
            return ResponseEntity.ok("Odontólogo eliminado correctamente");
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Odontólogo no encontrado");
        }
    }
}
