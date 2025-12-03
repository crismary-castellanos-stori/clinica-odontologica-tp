package com.clinicaOdontologica.UP.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PacienteRequestDTO {
    private String nombre;
    private String apellido;
    private Integer numeroContacto;
    private LocalDate fechaIngreso;
    private DomicilioRequestDTO domicilio;
    private String email;
}

