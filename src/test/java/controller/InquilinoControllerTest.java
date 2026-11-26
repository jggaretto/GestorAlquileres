package controller;

import model.Inquilino;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import repository.Conexion;
import repository.InquilinoDAO;
import repository.TestDatabaseHelper;
import view.panels.InquilinosPanel;

import javax.swing.JOptionPane;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class InquilinoControllerTest {

    private InquilinosPanel panel;
    private InquilinoDAO dao;

    @BeforeEach
    void setUp() {
        panel = new InquilinosPanel();
        dao = mock(InquilinoDAO.class);
        when(dao.listarTodos()).thenReturn(List.of(
                new Inquilino(1, "Marcos", "Rodriguez", "38111222", "2657-405678"),
                new Inquilino(2, "Sofia", "Lopez", "40222333", "2657-406789")
        ));
        new InquilinoController(panel, dao);
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testConstructorPorDefectoYCargaInicial() {
        TestDatabaseHelper.simularFalloDeConexion();
        InquilinosPanel otroPanel = new InquilinosPanel();
        new InquilinoController(otroPanel);
        assertEquals(0, otroPanel.getTabla().getRowCount());
        assertEquals(2, panel.getTabla().getRowCount());
    }

    @Test
    void testGuardarDniDuplicadoCamposVaciosExitoYFallo() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            // DNI duplicado
            panel.getTxtDni().setText("38111222");
            when(dao.existeDni("38111222")).thenReturn(true);
            panel.getBtnGuardar().doClick();
            verify(dao, never()).insertar(any());

            // Campos vacíos con DNI libre
            when(dao.existeDni("45000111")).thenReturn(false);
            panel.getTxtDni().setText("45000111");
            panel.getBtnGuardar().doClick();
            verify(dao, never()).insertar(any());

            // Insertar fallido y luego exitoso
            completarFormulario("Valeria", "Nunez", "45000111", "2657-999");
            when(dao.insertar(any(Inquilino.class))).thenReturn(false);
            panel.getBtnGuardar().doClick();

            when(dao.insertar(any(Inquilino.class))).thenReturn(true);
            panel.getBtnGuardar().doClick();
            assertEquals("", panel.getTxtNombre().getText());
        }
    }

    @Test
    void testSeleccionModificarYEliminar() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            panel.getBtnModificar().doClick();
            panel.getBtnEliminar().doClick();
            verify(dao, never()).modificar(any());
            verify(dao, never()).eliminar(anyInt());

            panel.getTabla().setRowSelectionInterval(0, 0);
            assertEquals("Marcos", panel.getTxtNombre().getText());

            // Campo vacío al modificar
            panel.getTxtTelefono().setText("");
            panel.getBtnModificar().doClick();
            verify(dao, never()).modificar(any());

            // Modificar fallido y exitoso
            panel.getTxtTelefono().setText("2657-111");
            when(dao.modificar(any(Inquilino.class))).thenReturn(false);
            panel.getBtnModificar().doClick();

            when(dao.modificar(any(Inquilino.class))).thenReturn(true);
            panel.getBtnModificar().doClick();
            assertEquals("", panel.getTxtNombre().getText());

            // Eliminar NO y luego SI (fallo y éxito)
            panel.getTabla().setRowSelectionInterval(1, 1);
            pane.when(() -> JOptionPane.showConfirmDialog(any(), any(), any(), anyInt()))
                    .thenReturn(JOptionPane.NO_OPTION);
            panel.getBtnEliminar().doClick();
            verify(dao, never()).eliminar(anyInt());

            pane.when(() -> JOptionPane.showConfirmDialog(any(), any(), any(), anyInt()))
                    .thenReturn(JOptionPane.YES_OPTION);
            when(dao.eliminar(2)).thenReturn(false);
            panel.getBtnEliminar().doClick();

            when(dao.eliminar(2)).thenReturn(true);
            panel.getBtnEliminar().doClick();
            verify(dao, times(2)).eliminar(2);
        }
    }

    @Test
    void testBuscarYLimpiar() {
        when(dao.buscar("Sofia")).thenReturn(List.of(
                new Inquilino(2, "Sofia", "Lopez", "40222333", "2657-406789")
        ));

        panel.getTxtBuscar().setText("Sofia");
        panel.getBtnBuscar().doClick();
        assertEquals(1, panel.getTabla().getRowCount());

        panel.getTxtBuscar().setText("");
        panel.getBtnBuscar().doClick();
        assertEquals(2, panel.getTabla().getRowCount());

        completarFormulario("A", "B", "1", "2");
        panel.getBtnLimpiar().doClick();
        assertEquals("", panel.getTxtApellido().getText());
    }

    private void completarFormulario(String nombre, String apellido, String dni, String tel) {
        panel.getTxtNombre().setText(nombre);
        panel.getTxtApellido().setText(apellido);
        panel.getTxtDni().setText(dni);
        panel.getTxtTelefono().setText(tel);
    }
}
