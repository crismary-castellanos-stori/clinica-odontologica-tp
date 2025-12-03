package com.clinicaOdontologica.UP.dto.mapper;

import com.clinicaOdontologica.UP.dto.DomicilioRequestDTO;
import com.clinicaOdontologica.UP.dto.DomicilioResponseDTO;
import com.clinicaOdontologica.UP.dto.PacienteRequestDTO;
import com.clinicaOdontologica.UP.dto.PacienteResponseDTO;
import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Paciente;
import org.springframework.stereotype.Component;

@Component
public class PacienteMapper {

    public Paciente toEntity(PacienteRequestDTO dto) {
        Paciente paciente = new Paciente();
        paciente.setNombre(dto.getNombre());
        paciente.setApellido(dto.getApellido());
        paciente.setNumeroContacto(dto.getNumeroContacto());
        paciente.setFechaIngreso(dto.getFechaIngreso());
        paciente.setEmail(dto.getEmail());
        
        if (dto.getDomicilio() != null) {
            Domicilio domicilio = new Domicilio();
            domicilio.setCalle(dto.getDomicilio().getCalle());
            domicilio.setNumero(dto.getDomicilio().getNumero());
            domicilio.setLocalidad(dto.getDomicilio().getLocalidad());
            domicilio.setProvincia(dto.getDomicilio().getProvincia());
            paciente.setDomicilio(domicilio);
        }
        
        return paciente;
    }

    public PacienteResponseDTO toDTO(Paciente paciente) {
        PacienteResponseDTO dto = new PacienteResponseDTO();
        dto.setId(paciente.getId());
        dto.setNombre(paciente.getNombre());
        dto.setApellido(paciente.getApellido());
        dto.setNumeroContacto(paciente.getNumeroContacto());
        dto.setFechaIngreso(paciente.getFechaIngreso());
        dto.setEmail(paciente.getEmail());
        
        if (paciente.getDomicilio() != null) {
            DomicilioResponseDTO domicilioDTO = new DomicilioResponseDTO();
            domicilioDTO.setId(paciente.getDomicilio().getId());
            domicilioDTO.setCalle(paciente.getDomicilio().getCalle());
            domicilioDTO.setNumero(paciente.getDomicilio().getNumero());
            domicilioDTO.setLocalidad(paciente.getDomicilio().getLocalidad());
            domicilioDTO.setProvincia(paciente.getDomicilio().getProvincia());
            dto.setDomicilio(domicilioDTO);
        }
        
        return dto;
    }

    public void updateEntityFromDTO(Paciente paciente, PacienteRequestDTO dto) {
        paciente.setNombre(dto.getNombre());
        paciente.setApellido(dto.getApellido());
        paciente.setNumeroContacto(dto.getNumeroContacto());
        paciente.setFechaIngreso(dto.getFechaIngreso());
        paciente.setEmail(dto.getEmail());
        
        if (dto.getDomicilio() != null) {
            if (paciente.getDomicilio() == null) {
                paciente.setDomicilio(new Domicilio());
            }
            paciente.getDomicilio().setCalle(dto.getDomicilio().getCalle());
            paciente.getDomicilio().setNumero(dto.getDomicilio().getNumero());
            paciente.getDomicilio().setLocalidad(dto.getDomicilio().getLocalidad());
            paciente.getDomicilio().setProvincia(dto.getDomicilio().getProvincia());
        }
    }
}

