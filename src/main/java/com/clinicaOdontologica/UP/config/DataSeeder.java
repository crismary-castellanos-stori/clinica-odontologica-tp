package com.clinicaOdontologica.UP.config;

import com.clinicaOdontologica.UP.entity.Domicilio;
import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.entity.Paciente;
import com.clinicaOdontologica.UP.entity.Turno;
import com.clinicaOdontologica.UP.repository.OdontologoRepository;
import com.clinicaOdontologica.UP.repository.PacienteRepository;
import com.clinicaOdontologica.UP.repository.TurnoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OdontologoRepository odontologoRepository;
    private final PacienteRepository pacienteRepository;
    private final TurnoRepository turnoRepository;

    public DataSeeder(
            OdontologoRepository odontologoRepository,
            PacienteRepository pacienteRepository,
            TurnoRepository turnoRepository
    ) {
        this.odontologoRepository = odontologoRepository;
        this.pacienteRepository = pacienteRepository;
        this.turnoRepository = turnoRepository;
    }

    @Override
    public void run(String... args) {
        cargarOdontologos();
        cargarPacientes();
        cargarTurnos();
    }

    private void cargarOdontologos() {
        if (odontologoRepository.count() > 0) {
            return;
        }

        List<Odontologo> odontologos = List.of(
                new Odontologo("Ana", "Gutiérrez", "MAT-1001"),
                new Odontologo("Bruno", "Martínez", "MAT-1002"),
                new Odontologo("Carla", "Sosa", "MAT-1003")
        );

        odontologoRepository.saveAll(odontologos);
    }

    private void cargarPacientes() {
        if (pacienteRepository.count() > 0) {
            return;
        }

        List<Paciente> pacientes = List.of(
                new Paciente(
                        "Lucía",
                        "Fernández",
                        1134567890,
                        LocalDate.now().minusDays(10),
                        new Domicilio("San Martín", 1234, "Buenos Aires", "Buenos Aires"),
                        "lucia.fernandez@example.com"
                ),
                new Paciente(
                        "Diego",
                        "Ramírez",
                        1122334455,
                        LocalDate.now().minusDays(5),
                        new Domicilio("Belgrano", 567, "Rosario", "Santa Fe"),
                        "diego.ramirez@example.com"
                ),
                new Paciente(
                        "María",
                        "Ponce",
                        1144455566,
                        LocalDate.now().minusDays(2),
                        new Domicilio("Rivadavia", 890, "Mendoza", "Mendoza"),
                        "maria.ponce@example.com"
                )
        );

        pacienteRepository.saveAll(pacientes);
    }

    private void cargarTurnos() {
        if (turnoRepository.count() > 0) {
            return;
        }

        List<Odontologo> odontologos = odontologoRepository.findAll();
        List<Paciente> pacientes = pacienteRepository.findAll();

        if (odontologos.isEmpty() || pacientes.isEmpty()) {
            return;
        }

        LocalDate baseDate = LocalDate.now().plusDays(1);

        List<Turno> turnos = List.of(
                new Turno(
                        LocalDateTime.of(baseDate, LocalTime.of(9, 0)),
                        odontologos.get(0),
                        pacientes.get(0)
                ),
                new Turno(
                        LocalDateTime.of(baseDate, LocalTime.of(10, 30)),
                        odontologos.get(1 % odontologos.size()),
                        pacientes.get(1 % pacientes.size())
                ),
                new Turno(
                        LocalDateTime.of(baseDate.plusDays(1), LocalTime.of(11, 15)),
                        odontologos.get(2 % odontologos.size()),
                        pacientes.get(2 % pacientes.size())
                )
        );

        turnoRepository.saveAll(turnos);
    }
}

