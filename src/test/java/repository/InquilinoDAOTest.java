package repository;

import model.Inquilino;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InquilinoDAOTest {

    private InquilinoDAO dao;

    @BeforeEach
    void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new InquilinoDAO();
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testListarBuscarPorIdYExisteDni() {
        List<Inquilino> todos = dao.listarTodos();
        assertEquals(3, todos.size());

        Inquilino encontrado = dao.buscarPorId(1);
        assertNotNull(encontrado);
        assertEquals("Marcos", encontrado.getNombre());

        assertNull(dao.buscarPorId(999));
        assertTrue(dao.existeDni("38111222"));
        assertFalse(dao.existeDni("00000000"));
    }

    @Test
    void testInsertarModificarYBuscarPorTextoONumero() {
        Inquilino nuevo = new Inquilino("Ramiro", "Castro", "42555666", "2657-888777");
        assertTrue(dao.insertar(nuevo));
        assertTrue(dao.existeDni("42555666"));

        // DNI duplicado falla
        assertFalse(dao.insertar(new Inquilino("Otro", "Castro", "42555666", "2657-000000")));

        List<Inquilino> porDni = dao.buscar("42555666");
        assertEquals(1, porDni.size());
        int idNuevo = porDni.get(0).getId();

        Inquilino actualizado = new Inquilino(idNuevo, "Ramiro Ezequiel", "Castro", "42555666", "2657-123123");
        assertTrue(dao.modificar(actualizado));

        List<Inquilino> porNombreCompleto = dao.buscar("Ramiro Ezequiel Castro");
        assertEquals(1, porNombreCompleto.size());
        assertEquals("2657-123123", porNombreCompleto.get(0).getTelefono());
    }

    @Test
    void testEliminarInquilinoSinContratoYConContrato() {
        // Inquilino 3 (Valeria Nunez) no tiene contratos asociados
        assertTrue(dao.eliminar(3));
        assertNull(dao.buscarPorId(3));

        // Inquilino 1 tiene contrato asociado (ON DELETE RESTRICT)
        assertFalse(dao.eliminar(1));
    }

    @Test
    void testManejoDeErroresDeConexion() {
        TestDatabaseHelper.simularFalloDeConexion();

        assertFalse(dao.insertar(new Inquilino("A", "B", "1", "2")));
        assertFalse(dao.modificar(new Inquilino(1, "A", "B", "1", "2")));
        assertFalse(dao.eliminar(1));
        assertTrue(dao.listarTodos().isEmpty());
        assertNull(dao.buscarPorId(1));
        assertTrue(dao.buscar("Marcos").isEmpty());
        assertTrue(dao.buscar("1").isEmpty());
        assertFalse(dao.existeDni("38111222"));
    }
}
