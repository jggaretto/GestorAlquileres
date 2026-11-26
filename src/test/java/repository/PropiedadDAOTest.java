package repository;

import model.Propiedad;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PropiedadDAOTest {

    private PropiedadDAO dao;

    @BeforeEach
    void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new PropiedadDAO();
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testListarYBuscar() {
        List<Propiedad> propiedades = dao.listar();
        assertEquals(5, propiedades.size());

        List<Propiedad> porDireccion = dao.buscar("Belgrano");
        assertEquals(1, porDireccion.size());
        assertEquals("Casa", porDireccion.get(0).getTipo());

        List<Propiedad> porTipo = dao.buscar("Departamento");
        assertEquals(2, porTipo.size());
    }

    @Test
    void testAgregarActualizarYEliminar() {
        Propiedad nueva = new Propiedad(0, "Pringles 550", "Oficina", 135000.0, true, 1);
        assertTrue(dao.agregar(nueva));
        assertEquals(6, dao.listar().size());

        // Propietario inexistente falla por FK
        assertFalse(dao.agregar(new Propiedad(0, "Falsa 123", "Casa", 100000.0, true, 999)));

        Propiedad creada = dao.buscar("Pringles 550").get(0);
        creada.setPrecioMensual(145000.0);
        creada.setDisponible(false);
        assertTrue(dao.actualizar(creada));

        Propiedad verificada = dao.buscar("Pringles 550").get(0);
        assertEquals(145000.0, verificada.getPrecioMensual());
        assertFalse(verificada.isDisponible());

        assertFalse(dao.actualizar(new Propiedad(999, "Inexistente", "Casa", 100.0, true, 1)));

        assertTrue(dao.eliminar(creada.getId()));
        assertFalse(dao.eliminar(999));

        // Propiedad 2 tiene contrato activo (ON DELETE RESTRICT)
        assertFalse(dao.eliminar(2));
    }

    @Test
    void testManejoDeErroresDeConexion() {
        TestDatabaseHelper.simularFalloDeConexion();

        assertFalse(dao.agregar(new Propiedad(0, "Dir", "Casa", 100.0, true, 1)));
        assertTrue(dao.listar().isEmpty());
        assertFalse(dao.actualizar(new Propiedad(1, "Dir", "Casa", 100.0, true, 1)));
        assertFalse(dao.eliminar(1));
        assertTrue(dao.buscar("Casa").isEmpty());
    }
}
