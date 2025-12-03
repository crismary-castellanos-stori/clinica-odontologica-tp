package com.clinicaOdontologica.UP.dto.mapper;

import com.clinicaOdontologica.UP.dto.OdontologoRequestDTO;
import com.clinicaOdontologica.UP.dto.OdontologoResponseDTO;
import com.clinicaOdontologica.UP.entity.Odontologo;
import org.springframework.stereotype.Component;

@Component
public class OdontologoMapper {

    public Odontologo toEntity(OdontologoRequestDTO dto) {
        Odontologo odontologo = new Odontologo();
        odontologo.setNombre(dto.getNombre());
        odontologo.setApellido(dto.getApellido());
        odontologo.setMatricula(dto.getMatricula());
        return odontologo;
    }

    public OdontologoResponseDTO toDTO(Odontologo odontologo) {
        OdontologoResponseDTO dto = new OdontologoResponseDTO();
        dto.setId(odontologo.getId());
        dto.setNombre(odontologo.getNombre());
        dto.setApellido(odontologo.getApellido());
        dto.setMatricula(odontologo.getMatricula());
        return dto;
    }

    public void updateEntityFromDTO(Odontologo odontologo, OdontologoRequestDTO dto) {
        odontologo.setNombre(dto.getNombre());
        odontologo.setApellido(dto.getApellido());
        odontologo.setMatricula(dto.getMatricula());
    }
}

