package controller;

import model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.UsuarioDAO;
import view.panels.LoginPanel;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoginControllerTest {

    private LoginPanel vista;
    private UsuarioDAO dao;
    private AtomicBoolean loginExitoso;

    @BeforeEach
    void setUp() {
        vista = new LoginPanel();
        dao = mock(UsuarioDAO.class);
        loginExitoso = new AtomicBoolean(false);
        new LoginController(vista, dao, () -> loginExitoso.set(true));
    }

    @Test
    void testCamposVaciosMuestraErrorYNoConsultaDao() {
        vista.getTxtUsuario().setText("");
        vista.getTxtContrasena().setText("");
        vista.getBtnIngresar().doClick();

        assertFalse(loginExitoso.get());
        verifyNoInteractions(dao);

        vista.getTxtUsuario().setText("admin");
        vista.getTxtContrasena().setText("");
        vista.getBtnIngresar().doClick();

        assertFalse(loginExitoso.get());
        verifyNoInteractions(dao);
    }

    @Test
    void testCredencialesIncorrectasLimpiaPasswordYNoIngresa() {
        when(dao.validarLogin("admin", "mal")).thenReturn(null);

        vista.getTxtUsuario().setText("admin");
        vista.getTxtContrasena().setText("mal");
        vista.getBtnIngresar().doClick();

        assertFalse(loginExitoso.get());
        assertEquals("", vista.getContrasena());
        verify(dao).validarLogin("admin", "mal");
    }

    @Test
    void testLoginExitosoPorBotonLimpiaCamposYEjecutaCallback() {
        when(dao.validarLogin("admin", "admin123")).thenReturn(new Usuario(1, "admin", "ADMIN"));

        vista.getTxtUsuario().setText("admin");
        vista.getTxtContrasena().setText("admin123");
        vista.getBtnIngresar().doClick();

        assertTrue(loginExitoso.get());
        assertEquals("", vista.getUsuario());
        assertEquals("", vista.getContrasena());
    }

    @Test
    void testEventosDeTecladoLimpianErrorYEnterDisparaLogin() {
        when(dao.validarLogin("admin", "admin123")).thenReturn(new Usuario(1, "admin", "ADMIN"));

        vista.getTxtUsuario().setText("admin");
        vista.getTxtContrasena().setText("admin123");

        KeyEvent teclaLetra = new KeyEvent(vista.getTxtUsuario(), KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_A, 'a');
        for (KeyListener kl : vista.getTxtUsuario().getKeyListeners()) {
            kl.keyPressed(teclaLetra);
        }
        assertFalse(loginExitoso.get());

        KeyEvent teclaEnter = new KeyEvent(vista.getTxtContrasena(), KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0, KeyEvent.VK_ENTER, '\n');
        for (KeyListener kl : vista.getTxtContrasena().getKeyListeners()) {
            kl.keyPressed(teclaEnter);
        }
        assertTrue(loginExitoso.get());
    }
}
