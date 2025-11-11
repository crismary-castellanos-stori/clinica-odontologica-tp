package com.clinicaOdontologica.UP;

import com.clinicaOdontologica.UP.entity.Odontologo;
import com.clinicaOdontologica.UP.service.OdontologoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class OdontologoServiceTest {

    @Autowired
    private OdontologoService odontologoService;

    private Odontologo crearOdontologo(String matricula) {
        return new Odontologo("Ana", "Lopez", matricula);
    }

    @Test
    void guardar_matriculaDuplicada_falla() {
        Odontologo primero = odontologoService.guardarOdontologo(crearOdontologo("MAT-ABC"));
        assertNotNull(primero.getId());

        Odontologo duplicado = crearOdontologo("MAT-ABC");

        assertThrows(DataIntegrityViolationException.class, () -> odontologoService.guardarOdontologo(duplicado));
    }

    @Test
    void obtenerPorMatricula_ok() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-777"));

        Optional<Odontologo> resultado = odontologoService.obtenerOdontologoPorMatricula("MAT-777");

        assertTrue(resultado.isPresent());
        assertEquals(odontologo.getId(), resultado.get().getId());
    }

    @Test
    void obtener_noExiste_devuelveOptionalVacio() {
        assertTrue(odontologoService.obtenerOdontologo(999999L).isEmpty());
    }

    @Test
    void actualizar_cambiaApellido_y_persiste() {
        Odontologo odontologo = odontologoService.guardarOdontologo(crearOdontologo("MAT-10"));
        odontologo.setApellido("M.");

        odontologoService.actualizarOdontologo(odontologo);

        Optional<Odontologo> recuperado = odontologoService.obtenerOdontologo(odontologo.getId());
        assertTrue(recuperado.isPresent());
        assertEquals("M.", recuperado.get().getApellido());
    }

    @Test
    void eliminar_inexistente_noExplota() {
        assertDoesNotThrow(() -> odontologoService.eliminarOdontologo(999999L));
    }

    @Test
    void listar_incluyeNuevoOdontologo() {
        int base = odontologoService.obtenerOdontologos().size();

        odontologoService.guardarOdontologo(crearOdontologo("MAT-12345"));

        assertEquals(base + 1, odontologoService.obtenerOdontologos().size());
    }
}
