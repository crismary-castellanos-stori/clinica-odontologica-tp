package com.clinicaOdontologica.UP.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DomicilioResponseDTO {
    private Integer id;
    private String calle;
    private Integer numero;
    private String localidad;
    private String provincia;
}

