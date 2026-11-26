package repository;

import model.Contrato;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContratoDAOTest {

    private ContratoDAO dao;

    @BeforeEach
    void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new ContratoDAO();
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testListarAgregarActualizarYEliminar() {
        List<Contrato> iniciales = dao.listar();
        assertEquals(2, iniciales.size());

        Contrato nuevo = new Contrato(
                0,
                1,
                3,
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2026, 6, 1),
                120000.0
        );
        assertTrue(dao.agregar(nuevo));
        assertEquals(3, dao.listar().size());

        // FK inválida falla
        Contrato invalido = new Contrato(0, 999, 999, LocalDate.now(), LocalDate.now().plusYears(1), 100000.0);
        assertFalse(dao.agregar(invalido));

        Contrato creado = dao.listar().get(2);
        creado.setMonto(135000.0);
        assertTrue(dao.actualizar(creado));
        assertEquals(135000.0, dao.listar().get(2).getMonto());

        Contrato inexistente = new Contrato(999, 1, 1, LocalDate.now(), LocalDate.now().plusYears(1), 100000.0);
        assertFalse(dao.actualizar(inexistente));

        assertTrue(dao.eliminar(creado.getId()));
        assertFalse(dao.eliminar(999));
    }

    @Test
    void testManejoDeErroresDeConexion() {
        TestDatabaseHelper.simularFalloDeConexion();

        Contrato dummy = new Contrato(1, 1, 1, LocalDate.now(), LocalDate.now().plusMonths(12), 100000.0);
        assertFalse(dao.agregar(dummy));
        assertTrue(dao.listar().isEmpty());
        assertFalse(dao.actualizar(dummy));
        assertFalse(dao.eliminar(1));
    }
}
