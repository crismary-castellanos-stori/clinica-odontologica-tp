package com.clinicaOdontologica.UP.repository;

import com.clinicaOdontologica.UP.entity.Turno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TurnoRepository extends JpaRepository<Turno,Long>{
    List<Turno> findByPacienteId(Long pacienteId);
    List<Turno> findByOdontologoId(Long odontologoId);
}