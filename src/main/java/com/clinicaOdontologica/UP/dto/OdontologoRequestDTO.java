package com.clinicaOdontologica.UP.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OdontologoRequestDTO {
    private String nombre;
    private String apellido;
    private String matricula;
}

