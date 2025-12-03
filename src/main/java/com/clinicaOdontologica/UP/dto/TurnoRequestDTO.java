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
public class TurnoRequestDTO {
    private Long id; // Solo para actualización
    private LocalDateTime fecha;
    private Long odontologoId;
    private Long pacienteId;
}

