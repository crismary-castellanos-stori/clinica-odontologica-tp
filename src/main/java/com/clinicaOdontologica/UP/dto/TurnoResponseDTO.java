package com.clinicaOdontologica.UP.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TurnoResponseDTO {
    private Long id;
    private LocalDateTime fecha;
    private OdontologoResponseDTO odontologo;
    private PacienteResponseDTO paciente;
}

