package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.BadRequestException;
import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.Exceptions.ResourceConflictException;
import com.clinicaOdontologica.UP.dto.OdontologoRequestDTO;
import com.clinicaOdontologica.UP.dto.OdontologoResponseDTO;
import com.clinicaOdontologica.UP.dto.TurnoResponseDTO;
import com.clinicaOdontologica.UP.dto.mapper.OdontologoMapper;
import com.clinicaOdontologica.UP.dto.mapper.TurnoMapper;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/odontologo")
public class OdontologoController {

    private final OdontologoService odontologoService;
    private final TurnoService turnoService;
    private final OdontologoMapper odontologoMapper;
    private final TurnoMapper turnoMapper;

    @Autowired
    public OdontologoController(OdontologoService odontologoService, TurnoService turnoService,
                                 OdontologoMapper odontologoMapper, TurnoMapper turnoMapper) {
        this.odontologoService = odontologoService;
        this.turnoService = turnoService;
        this.odontologoMapper = odontologoMapper;
        this.turnoMapper = turnoMapper;
    }

    @GetMapping()
    public ResponseEntity<List<OdontologoResponseDTO>> buscarTodos(){
        List<OdontologoResponseDTO> odontologosDTO = odontologoService.obtenerOdontologos().stream()
                .map(odontologoMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(odontologosDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OdontologoResponseDTO> buscarPorId(@PathVariable Long id){
        Odontologo odontologo = odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));
        return ResponseEntity.ok(odontologoMapper.toDTO(odontologo));
    }

    @GetMapping("/matricula/{matricula}")
    public ResponseEntity<OdontologoResponseDTO> buscarPorMatricula(@PathVariable String matricula){
        Odontologo odontologo = odontologoService.obtenerOdontologoPorMatricula(matricula)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con matrícula " + matricula + " no encontrado"));
        return ResponseEntity.ok(odontologoMapper.toDTO(odontologo));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<Map<String, Object>> buscarDetalleConTurnos(@PathVariable Long id){
        Odontologo odontologo = odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));
        
        List<Turno> turnos = turnoService.obtenerTurnosPorOdontologo(id);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("odontologo", odontologoMapper.toDTO(odontologo));
        respuesta.put("turnos", turnos.stream()
                .map(turnoMapper::toDTO)
                .collect(Collectors.toList()));
        respuesta.put("cantidadTurnos", turnos.size());
        
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}/turnos")
    public ResponseEntity<List<TurnoResponseDTO>> obtenerTurnosDelOdontologo(@PathVariable Long id){
        odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));
        
        List<TurnoResponseDTO> turnosDTO = turnoService.obtenerTurnosPorOdontologo(id).stream()
                .map(turnoMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(turnosDTO);
    }

    @PostMapping()
    public ResponseEntity<OdontologoResponseDTO> guardar(@RequestBody OdontologoRequestDTO odontologoDTO){
        validarCamposObligatorios(odontologoDTO);
        asegurarMatriculaDisponible(odontologoDTO.getMatricula());
        
        Odontologo odontologo = odontologoMapper.toEntity(odontologoDTO);
        Odontologo odontologoGuardado = odontologoService.guardarOdontologo(odontologo);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(odontologoMapper.toDTO(odontologoGuardado));
    }

    @PutMapping()
    public ResponseEntity<OdontologoResponseDTO> actualizar(@RequestBody OdontologoRequestDTO odontologoDTO, @RequestParam(required = false) Long id){
        if (id == null) {
            throw new BadRequestException("El id del odontólogo es obligatorio para la actualización. Envíelo como query parameter: ?id=1");
        }

        Odontologo odontologo = odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));

        validarCamposObligatorios(odontologoDTO);
        asegurarMatriculaDisponibleParaActualizacion(odontologoDTO.getMatricula(), id);

        odontologoMapper.updateEntityFromDTO(odontologo, odontologoDTO);
        odontologoService.actualizarOdontologo(odontologo);
        
        return ResponseEntity.ok(odontologoMapper.toDTO(odontologo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        odontologoService.obtenerOdontologo(id)
                .orElseThrow(() -> new ResourceNotFoundException("Odontólogo con id " + id + " no encontrado"));

        odontologoService.eliminarOdontologo(id);
        return ResponseEntity.ok("Odontólogo eliminado correctamente");
    }

    private void validarCamposObligatorios(OdontologoRequestDTO odontologoDTO) {
        if(odontologoDTO.getNombre() == null || odontologoDTO.getNombre().trim().isEmpty()){
            throw new BadRequestException("El nombre es obligatorio");
        }
        if(odontologoDTO.getApellido() == null || odontologoDTO.getApellido().trim().isEmpty()){
            throw new BadRequestException("El apellido es obligatorio");
        }
        if(odontologoDTO.getMatricula() == null || odontologoDTO.getMatricula().trim().isEmpty()){
            throw new BadRequestException("La matrícula es obligatoria");
        }
    }

    private void asegurarMatriculaDisponible(String matricula) {
        odontologoService.obtenerOdontologoPorMatricula(matricula)
                .ifPresent(existing -> {
                    throw new ResourceConflictException("Ya existe un odontólogo registrado con esa matrícula");
                });
    }

    private void asegurarMatriculaDisponibleParaActualizacion(String matricula, Long id) {
        odontologoService.obtenerOdontologoPorMatricula(matricula)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResourceConflictException("Ya existe un odontólogo registrado con esa matrícula");
                    }
                });
    }
}
