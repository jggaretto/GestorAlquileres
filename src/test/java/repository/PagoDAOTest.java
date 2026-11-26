package repository;

import model.Pago;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PagoDAOTest {

    private PagoDAO dao;

    @BeforeEach
    void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new PagoDAO();
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testListarAgregarActualizarYEliminar() {
        List<Pago> iniciales = dao.listar();
        assertEquals(5, iniciales.size());

        Pago nuevo = new Pago(0, "Mayo 2025", 200000.0, "Pagado", LocalDate.of(2025, 5, 5), 1);
        assertTrue(dao.agregar(nuevo));
        assertEquals(6, dao.listar().size());

        // Estado inválido viola CHECK (estado IN ('Pagado', 'Pendiente'))
        Pago estadoInvalido = new Pago(0, "Junio 2025", 200000.0, "Anulado", LocalDate.of(2025, 6, 5), 1);
        assertFalse(dao.agregar(estadoInvalido));

        Pago creado = dao.listar().get(5);
        creado.setEstado("Pendiente");
        creado.setMonto(210000.0);
        assertTrue(dao.actualizar(creado));

        Pago inexistente = new Pago(999, "Julio 2025", 100.0, "Pagado", LocalDate.of(2025, 7, 1), 1);
        assertFalse(dao.actualizar(inexistente));

        assertTrue(dao.eliminar(creado.getId()));
        assertFalse(dao.eliminar(999));
    }

    @Test
    void testManejoDeErroresDeConexion() {
        TestDatabaseHelper.simularFalloDeConexion();

        Pago dummy = new Pago(1, "Mayo 2025", 100000.0, "Pagado", LocalDate.now(), 1);
        assertFalse(dao.agregar(dummy));
        assertTrue(dao.listar().isEmpty());
        assertFalse(dao.actualizar(dummy));
        assertFalse(dao.eliminar(1));
    }
}
