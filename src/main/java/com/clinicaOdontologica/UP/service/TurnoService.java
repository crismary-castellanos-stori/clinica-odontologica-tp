package com.clinicaOdontologica.UP.service;

import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.repository.TurnoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TurnoService {

    private final TurnoRepository turnoRepository;

    @Autowired
    public TurnoService(TurnoRepository turnoRepository) {
        this.turnoRepository = turnoRepository;
    }

    public Turno guardarTurno(Turno turno) {
        return turnoRepository.save(turno);
    }

    public List<Turno> obtenerTurnos() {
        return turnoRepository.findAll();
    }

    public Optional<Turno> obtenerTurno(Long id) {
        return turnoRepository.findById(id);
    }

    public void eliminarTurno(Long id) {
        turnoRepository.deleteById(id);
    }

    public void actualizarTurno(Turno turno) {
        turnoRepository.save(turno);
    }

    public List<Turno> obtenerTurnosPorPaciente(Long pacienteId) {
        return turnoRepository.findByPacienteId(pacienteId);
    }

    public List<Turno> obtenerTurnosPorOdontologo(Long odontologoId) {
        return turnoRepository.findByOdontologoId(odontologoId);
    }
}
