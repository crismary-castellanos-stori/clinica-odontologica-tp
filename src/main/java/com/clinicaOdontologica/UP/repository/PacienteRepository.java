package com.clinicaOdontologica.UP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.clinicaOdontologica.UP.entity.Paciente;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByEmail(String email);
}
