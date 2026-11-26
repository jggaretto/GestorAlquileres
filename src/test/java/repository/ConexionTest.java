package repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class ConexionTest {

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testConexionValidaEnMemoria() throws Exception {
        new Conexion();
        Conexion.configurar(TestDatabaseHelper.H2_URL, TestDatabaseHelper.H2_USER, TestDatabaseHelper.H2_PASS);

        try (Connection conn = Conexion.getConexion()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @Test
    void testConexionFallidaRetornaNull() {
        TestDatabaseHelper.simularFalloDeConexion();
        assertNull(Conexion.getConexion());
    }
}
