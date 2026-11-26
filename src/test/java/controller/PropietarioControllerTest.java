package controller;

import model.Propietario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import repository.Conexion;
import repository.PropietarioDAO;
import repository.TestDatabaseHelper;
import view.panels.PropietariosPanel;

import javax.swing.JOptionPane;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PropietarioControllerTest {

    private PropietariosPanel panel;
    private PropietarioDAO dao;

    @BeforeEach
    void setUp() {
        panel = new PropietariosPanel();
        dao = mock(PropietarioDAO.class);
        when(dao.listar()).thenReturn(List.of(
                new Propietario(1, "Carlos", "Mendez", "20123456", "2657-401234", "carlos@mail.com"),
                new Propietario(2, "Laura", "Figueroa", "22345678", "2657-402345", "laura@mail.com")
        ));
        new PropietarioController(panel, dao);
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testConstructorPorDefectoYCargaInicial() {
        TestDatabaseHelper.simularFalloDeConexion();
        PropietariosPanel otroPanel = new PropietariosPanel();
        new PropietarioController(otroPanel);
        assertEquals(0, otroPanel.getTabla().getRowCount());
        assertEquals(2, panel.getTabla().getRowCount());
    }

    @Test
    void testGuardarValidacionesExitoYFallo() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            // Campos vacíos
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Guardado fallido
            completarFormulario("Ana", "Gomez", "30111222", "2657-111", "ana@mail.com");
            when(dao.agregar(any(Propietario.class))).thenReturn(false);
            panel.getBtnGuardar().doClick();
            verify(dao, times(1)).agregar(any(Propietario.class));

            // Guardado exitoso limpia formulario
            when(dao.agregar(any(Propietario.class))).thenReturn(true);
            panel.getBtnGuardar().doClick();
            assertEquals("", panel.getTxtNombre().getText());
        }
    }

    @Test
    void testSeleccionTablaModificarYEliminar() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            // Sin selección
            panel.getBtnModificar().doClick();
            panel.getBtnEliminar().doClick();
            verify(dao, never()).actualizar(any());
            verify(dao, never()).eliminar(anyInt());

            // Seleccionar fila 0 carga formulario
            panel.getTabla().setRowSelectionInterval(0, 0);
            assertEquals("Carlos", panel.getTxtNombre().getText());

            // Modificar con campo vacío
            panel.getTxtEmail().setText("");
            panel.getBtnModificar().doClick();
            verify(dao, never()).actualizar(any());

            // Modificar fallido y luego exitoso
            panel.getTxtEmail().setText("carlos@nuevo.com");
            when(dao.actualizar(any(Propietario.class))).thenReturn(false);
            panel.getBtnModificar().doClick();

            when(dao.actualizar(any(Propietario.class))).thenReturn(true);
            panel.getBtnModificar().doClick();
            assertEquals("", panel.getTxtNombre().getText());

            // Eliminar cancelando (NO_OPTION)
            panel.getTabla().setRowSelectionInterval(1, 1);
            pane.when(() -> JOptionPane.showConfirmDialog(any(), any(), any(), anyInt()))
                    .thenReturn(JOptionPane.NO_OPTION);
            panel.getBtnEliminar().doClick();
            verify(dao, never()).eliminar(anyInt());

            // Eliminar confirmando: fallo y éxito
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
        when(dao.buscar("Laura")).thenReturn(List.of(
                new Propietario(2, "Laura", "Figueroa", "22345678", "2657-402345", "laura@mail.com")
        ));

        panel.getTxtBuscar().setText("Laura");
        panel.getBtnBuscar().doClick();
        assertEquals(1, panel.getTabla().getRowCount());

        panel.getTxtBuscar().setText("   ");
        panel.getBtnBuscar().doClick();
        assertEquals(2, panel.getTabla().getRowCount());

        completarFormulario("X", "Y", "1", "2", "x@y.com");
        panel.getBtnLimpiar().doClick();
        assertEquals("", panel.getTxtDni().getText());
    }

    private void completarFormulario(String nombre, String apellido, String dni, String tel, String email) {
        panel.getTxtNombre().setText(nombre);
        panel.getTxtApellido().setText(apellido);
        panel.getTxtDni().setText(dni);
        panel.getTxtTelefono().setText(tel);
        panel.getTxtEmail().setText(email);
    }
}
