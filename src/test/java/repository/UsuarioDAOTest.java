package repository;

import model.Usuario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UsuarioDAOTest {

    private UsuarioDAO dao;

    @BeforeEach
    public void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new UsuarioDAO();
    }

    @AfterEach
    public void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    public void testLoginExitoso() {
        Usuario resultado = dao.validarLogin("admin", "admin123");

        assertNotNull(resultado, "El usuario debería haber sido encontrado");
        assertEquals(1, resultado.getId());
        assertEquals("admin", resultado.getUsername(), "El username debe coincidir");
        assertEquals("ADMIN", resultado.getRol(), "El rol debe ser ADMIN");
    }

    @Test
    public void testLoginFallidoPorContrasenaIncorrecta() {
        Usuario resultado = dao.validarLogin("admin", "claveEquivocada");

        assertNull(resultado, "El usuario no debería ser validado con clave incorrecta");
    }

    @Test
    public void testLoginFallidoPorUsuarioInexistente() {
        Usuario resultado = dao.validarLogin("usuarioFantasma", "admin123");

        assertNull(resultado, "Un usuario que no existe en la BD debe retornar null");
    }

    @Test
    public void testLoginConFalloDeConexionRetornaNull() {
        TestDatabaseHelper.simularFalloDeConexion();

        assertNull(dao.validarLogin("admin", "admin123"));
    }
}
