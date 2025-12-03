package com.clinicaOdontologica.UP.Controller;

import com.clinicaOdontologica.UP.Exceptions.BadRequestException;
import com.clinicaOdontologica.UP.Exceptions.ResourceNotFoundException;
import com.clinicaOdontologica.UP.Exceptions.ResourceConflictException;
import com.clinicaOdontologica.UP.Exceptions.ValidationException;
import com.clinicaOdontologica.UP.dto.PacienteRequestDTO;
import com.clinicaOdontologica.UP.dto.PacienteResponseDTO;
import com.clinicaOdontologica.UP.dto.TurnoResponseDTO;
import com.clinicaOdontologica.UP.dto.mapper.PacienteMapper;
import com.clinicaOdontologica.UP.dto.mapper.TurnoMapper;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/paciente")
public class PacienteController {

    private final PacienteService pacienteService;
    private final TurnoService turnoService;
    private final PacienteMapper pacienteMapper;
    private final TurnoMapper turnoMapper;

    @Autowired
    public PacienteController(PacienteService pacienteService, TurnoService turnoService, 
                              PacienteMapper pacienteMapper, TurnoMapper turnoMapper) {
        this.pacienteService = pacienteService;
        this.turnoService = turnoService;
        this.pacienteMapper = pacienteMapper;
        this.turnoMapper = turnoMapper;
    }

    @GetMapping()
    public ResponseEntity<List<PacienteResponseDTO>> buscarTodos(){
        List<PacienteResponseDTO> pacientesDTO = pacienteService.obtenerPaciente().stream()
                .map(pacienteMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pacientesDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PacienteResponseDTO> buscarPorId(@PathVariable Long id){
        Paciente paciente = pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));
        return ResponseEntity.ok(pacienteMapper.toDTO(paciente));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<PacienteResponseDTO> buscarPorEmail(@PathVariable String email) {
        Paciente paciente = pacienteService.obtenerPacienteByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con email " + email + " no encontrado"));
        return ResponseEntity.ok(pacienteMapper.toDTO(paciente));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<Map<String, Object>> buscarDetalleConTurnos(@PathVariable Long id){
        Paciente paciente = pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));
        
        List<Turno> turnos = turnoService.obtenerTurnosPorPaciente(id);
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("paciente", pacienteMapper.toDTO(paciente));
        respuesta.put("turnos", turnos.stream()
                .map(turnoMapper::toDTO)
                .collect(Collectors.toList()));
        respuesta.put("cantidadTurnos", turnos.size());
        
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}/turnos")
    public ResponseEntity<List<TurnoResponseDTO>> obtenerTurnosDelPaciente(@PathVariable Long id){
        pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));
        
        List<TurnoResponseDTO> turnosDTO = turnoService.obtenerTurnosPorPaciente(id).stream()
                .map(turnoMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(turnosDTO);
    }

    @PostMapping()
    public ResponseEntity<PacienteResponseDTO> guardar(@RequestBody PacienteRequestDTO pacienteDTO){
        validarCamposObligatorios(pacienteDTO);
        validarEmailDisponible(pacienteDTO.getEmail());
        
        Paciente paciente = pacienteMapper.toEntity(pacienteDTO);
        Paciente pacienteGuardado = pacienteService.guardarPaciente(paciente);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteMapper.toDTO(pacienteGuardado));
    }

    @PutMapping()
    public ResponseEntity<PacienteResponseDTO> actualizar(@RequestBody PacienteRequestDTO pacienteDTO, @RequestParam(required = false) Long id){
        if (id == null) {
            throw new BadRequestException("El id del paciente es obligatorio para la actualización. Envíelo como query parameter: ?id=1");
        }

        Paciente paciente = pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));

        validarCamposObligatorios(pacienteDTO);
        validarEmailDisponibleParaActualizacion(pacienteDTO.getEmail(), id);

        pacienteMapper.updateEntityFromDTO(paciente, pacienteDTO);
        pacienteService.actualizarPaciente(paciente);
        
        return ResponseEntity.ok(pacienteMapper.toDTO(paciente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id){
        pacienteService.obtenerPaciente(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente con id " + id + " no encontrado"));

        pacienteService.eliminarPaciente(id);
        return ResponseEntity.ok("Paciente eliminado correctamente");
    }

    private void validarCamposObligatorios(PacienteRequestDTO pacienteDTO) {
        if(pacienteDTO.getNombre() == null || pacienteDTO.getNombre().trim().isEmpty()){
            throw new BadRequestException("El nombre es obligatorio");
        }
        if(pacienteDTO.getApellido() == null || pacienteDTO.getApellido().trim().isEmpty()){
            throw new BadRequestException("El apellido es obligatorio");
        }
        if(pacienteDTO.getEmail() == null || pacienteDTO.getEmail().trim().isEmpty()){
            throw new BadRequestException("El email es obligatorio");
        }
        if(!validarFormatoEmail(pacienteDTO.getEmail())){
            throw new ValidationException("El formato del email no es válido");
        }
        if(pacienteDTO.getFechaIngreso() == null){
            throw new BadRequestException("La fecha de ingreso es obligatoria");
        }
        if(pacienteDTO.getNumeroContacto() == null){
            throw new BadRequestException("El número de contacto es obligatorio");
        }
        if(pacienteDTO.getDomicilio() == null){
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

    private void validarEmailDisponibleParaActualizacion(String email, Long id) {
        pacienteService.obtenerPacienteByEmail(email)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new ResourceConflictException("Ya existe un paciente registrado con ese email");
                    }
                });
    }
}
