package com.clinicaOdontologica.UP.service;

import com.clinicaOdontologica.UP.Exceptions.ResourceConflictException;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    @Autowired
    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public Paciente guardarPaciente(Paciente paciente) {
        pacienteRepository.findByEmail(paciente.getEmail())
                .ifPresent(existing -> {
                    throw new ResourceConflictException("Ya existe un paciente con ese email");
                });
        return pacienteRepository.save(paciente);
    }

    public List<Paciente> obtenerPaciente(){
        return pacienteRepository.findAll();
    }

    public Optional<Paciente> obtenerPaciente(Long id){
        return pacienteRepository.findById(id);
    }

    public Optional<Paciente> obtenerPacienteByEmail(String email){
        return pacienteRepository.findByEmail(email);
    }

    public void eliminarPaciente(Long id){
        pacienteRepository.deleteById(id);
    }

    public void actualizarPaciente(Paciente paciente){
        pacienteRepository.findByEmail(paciente.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(paciente.getId())) {
                        throw new ResourceConflictException("Ya existe un paciente con ese email");
                    }
                });
        pacienteRepository.save(paciente);
    }
}
