package repository;

import model.Propietario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PropietarioDAOTest {

    private PropietarioDAO dao;

    @BeforeEach
    void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new PropietarioDAO();
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testListarCargaDatosIniciales() {
        List<Propietario> lista = dao.listar();
        assertEquals(4, lista.size());
        assertEquals("Carlos", lista.get(0).getNombre());
    }

    @Test
    void testAgregarYBuscarPorDniYTexto() {
        Propietario nuevo = new Propietario("Elena", "Suarez", "31999888", "2657-555555", "elena@mail.com");
        assertTrue(dao.agregar(nuevo));
        assertEquals(5, dao.listar().size());

        // DNI duplicado falla por restricción UNIQUE
        assertFalse(dao.agregar(new Propietario("Otra", "Persona", "31999888", "123", "x@mail.com")));

        List<Propietario> porDni = dao.buscar("31999888");
        assertEquals(1, porDni.size());
        assertEquals("Elena", porDni.get(0).getNombre());

        List<Propietario> porApellido = dao.buscar("Suarez");
        assertEquals(1, porApellido.size());
        assertEquals("31999888", porApellido.get(0).getDni());
    }

    @Test
    void testActualizarExistenteYNoExistente() {
        Propietario editado = new Propietario(1, "Carlos Alberto", "Mendez", "20123456", "2657-999999", "nuevo@gmail.com");
        assertTrue(dao.actualizar(editado));

        List<Propietario> resultado = dao.buscar("1");
        assertTrue(resultado.stream().anyMatch(p -> "Carlos Alberto".equals(p.getNombre())));

        Propietario inexistente = new Propietario(999, "Nadie", "Nada", "99999999", "000", "n@n.com");
        assertFalse(dao.actualizar(inexistente));
    }

    @Test
    void testEliminarSinPropiedadesYRestriccionConPropiedades() {
        Propietario nuevo = new Propietario("Pedro", "Libre", "35777666", "2657-000111", "pedro@mail.com");
        assertTrue(dao.agregar(nuevo));
        int idNuevo = dao.buscar("35777666").get(0).getId();

        assertTrue(dao.eliminar(idNuevo));
        assertFalse(dao.eliminar(999));

        // El propietario 1 tiene propiedades asociadas (ON DELETE RESTRICT)
        assertFalse(dao.eliminar(1));
    }

    @Test
    void testManejoDeErroresDeConexion() {
        TestDatabaseHelper.simularFalloDeConexion();

        assertFalse(dao.agregar(new Propietario("A", "B", "1", "2", "a@b.com")));
        assertTrue(dao.listar().isEmpty());
        assertFalse(dao.actualizar(new Propietario(1, "A", "B", "1", "2", "a@b.com")));
        assertFalse(dao.eliminar(1));
        assertTrue(dao.buscar("Carlos").isEmpty());
    }
}
