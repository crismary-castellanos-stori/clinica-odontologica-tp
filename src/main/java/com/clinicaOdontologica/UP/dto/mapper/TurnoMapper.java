package com.clinicaOdontologica.UP.dto.mapper;

import com.clinicaOdontologica.UP.dto.TurnoRequestDTO;
import com.clinicaOdontologica.UP.dto.TurnoResponseDTO;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TurnoMapper {

    @Autowired
    private OdontologoMapper odontologoMapper;

    @Autowired
    private PacienteMapper pacienteMapper;

    public Turno toEntity(TurnoRequestDTO dto, Odontologo odontologo, Paciente paciente) {
        Turno turno = new Turno();
        turno.setFecha(dto.getFecha());
        turno.setOdontologo(odontologo);
        turno.setPaciente(paciente);
        return turno;
    }

    public TurnoResponseDTO toDTO(Turno turno) {
        TurnoResponseDTO dto = new TurnoResponseDTO();
        dto.setId(turno.getId());
        dto.setFecha(turno.getFecha());
        dto.setOdontologo(odontologoMapper.toDTO(turno.getOdontologo()));
        dto.setPaciente(pacienteMapper.toDTO(turno.getPaciente()));
        return dto;
    }

    public void updateEntityFromDTO(Turno turno, TurnoRequestDTO dto, Odontologo odontologo, Paciente paciente) {
        turno.setFecha(dto.getFecha());
        turno.setOdontologo(odontologo);
        turno.setPaciente(paciente);
    }
}

