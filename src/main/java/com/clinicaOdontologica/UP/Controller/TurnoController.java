package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.BadRequestException;
import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.Exceptions.ValidationException;
import com.clinicaOdontologica.UP.dto.TurnoRequestDTO;
import com.clinicaOdontologica.UP.dto.TurnoResponseDTO;
import com.clinicaOdontologica.UP.dto.mapper.TurnoMapper;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/turno")
public class TurnoController {

    private final TurnoService turnoService;
    private final OdontologoService odontologoService;
    private final PacienteService pacienteService;
    private final TurnoMapper turnoMapper;

    @Autowired
    public TurnoController(TurnoService turnoService, OdontologoService odontologoService, 
                          PacienteService pacienteService, TurnoMapper turnoMapper) {
        this.turnoService = turnoService;
        this.odontologoService = odontologoService;
        this.pacienteService = pacienteService;
        this.turnoMapper = turnoMapper;
    }

    @GetMapping()
    public ResponseEntity<List<TurnoResponseDTO>> buscarTodos(){
        List<TurnoResponseDTO> turnosDTO = turnoService.obtenerTurnos().stream()
                .map(turnoMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(turnosDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurnoResponseDTO> buscarPorId(@PathVariable Long id){
        Turno turno = turnoService.obtenerTurno(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + id + " no encontrado"));
        return ResponseEntity.ok(turnoMapper.toDTO(turno));
    }

    @PostMapping()
    public ResponseEntity<TurnoResponseDTO> guardar(@RequestBody TurnoRequestDTO turnoDTO){
        validarDatosBasicos(turnoDTO);
        
        Odontologo odontologo = odontologoService.obtenerOdontologo(turnoDTO.getOdontologoId())
                .orElseThrow(() -> new ResourceNotFoundException("El odontólogo con ID " + turnoDTO.getOdontologoId() + " no existe"));
        
        Paciente paciente = pacienteService.obtenerPaciente(turnoDTO.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("El paciente con ID " + turnoDTO.getPacienteId() + " no existe"));
        
        Turno turno = turnoMapper.toEntity(turnoDTO, odontologo, paciente);
        Turno turnoGuardado = turnoService.guardarTurno(turno);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(turnoMapper.toDTO(turnoGuardado));
    }

    @PutMapping()
    public ResponseEntity<TurnoResponseDTO> actualizar(@RequestBody TurnoRequestDTO turnoDTO, @RequestParam(required = false) Long id){
        Long turnoId = (id != null) ? id : turnoDTO.getId();
        
        if (turnoId == null) {
            throw new BadRequestException("El id del turno es obligatorio para la actualización. Envíelo como query parameter: ?id=1");
        }

        Turno turno = turnoService.obtenerTurno(turnoId)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + turnoId + " no encontrado"));

        validarDatosBasicos(turnoDTO);
        
        Odontologo odontologo = odontologoService.obtenerOdontologo(turnoDTO.getOdontologoId())
                .orElseThrow(() -> new ResourceNotFoundException("El odontólogo con ID " + turnoDTO.getOdontologoId() + " no existe"));
        
        Paciente paciente = pacienteService.obtenerPaciente(turnoDTO.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("El paciente con ID " + turnoDTO.getPacienteId() + " no existe"));

        turnoMapper.updateEntityFromDTO(turno, turnoDTO, odontologo, paciente);
        turnoService.actualizarTurno(turno);
        
        return ResponseEntity.ok(turnoMapper.toDTO(turno));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        turnoService.obtenerTurno(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + id + " no encontrado"));

        turnoService.eliminarTurno(id);
        return ResponseEntity.ok("Turno eliminado correctamente");
    }

    private void validarDatosBasicos(TurnoRequestDTO turnoDTO) {
        if(turnoDTO.getFecha() == null){
            throw new BadRequestException("La fecha es obligatoria");
        }
        if(turnoDTO.getFecha().isBefore(LocalDateTime.now())){
            throw new ValidationException("No se pueden crear turnos con fechas pasadas");
        }
        if(turnoDTO.getOdontologoId() == null){
            throw new BadRequestException("El odontólogo es obligatorio y debe tener un ID");
        }
        if(turnoDTO.getPacienteId() == null){
            throw new BadRequestException("El paciente es obligatorio y debe tener un ID");
        }
    }
}
