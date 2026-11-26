package controller;

import model.Propiedad;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import repository.Conexion;
import repository.PropiedadDAO;
import repository.TestDatabaseHelper;
import view.panels.PropiedadesPanel;

import javax.swing.JOptionPane;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PropiedadControllerTest {

    private PropiedadesPanel panel;
    private PropiedadDAO dao;

    @BeforeEach
    void setUp() {
        panel = new PropiedadesPanel();
        dao = mock(PropiedadDAO.class);
        when(dao.listar()).thenReturn(List.of(
                new Propiedad(1, "Av. San Martin 1250", "Departamento", 120000.0, true, 1),
                new Propiedad(2, "Belgrano 430", "Casa", 200000.0, false, 1)
        ));
        new PropiedadController(panel, dao);
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testConstructorPorDefectoYCargaInicial() {
        TestDatabaseHelper.simularFalloDeConexion();
        PropiedadesPanel otroPanel = new PropiedadesPanel();
        new PropiedadController(otroPanel);
        assertEquals(0, otroPanel.getTabla().getRowCount());
        assertEquals(2, panel.getTabla().getRowCount());
        assertEquals("Sí", panel.getTabla().getValueAt(0, 4));
        assertEquals("No", panel.getTabla().getValueAt(1, 4));
    }

    @Test
    void testGuardarValidacionesExitoYFallo() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            // Campos vacíos
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Número inválido
            completarFormulario("Mitre 88", "Local", "abc", "1", 0);
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Guardado fallido y luego exitoso (con formato moneda argentino y No disponible)
            completarFormulario("Mitre 88", "Local", "$ 90.000,00", "2", 1);
            when(dao.agregar(any(Propiedad.class))).thenReturn(false);
            panel.getBtnGuardar().doClick();

            when(dao.agregar(any(Propiedad.class))).thenReturn(true);
            panel.getBtnGuardar().doClick();
            assertEquals("", panel.getTxtDireccion().getText());
            assertEquals(0, panel.getCmbDisponible().getSelectedIndex());
        }
    }

    @Test
    void testSeleccionTablaModificarYEliminar() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            panel.getBtnModificar().doClick();
            panel.getBtnEliminar().doClick();
            verify(dao, never()).actualizar(any());
            verify(dao, never()).eliminar(anyInt());

            // Seleccionar disponible ("Sí") y no disponible ("No")
            panel.getTabla().setRowSelectionInterval(0, 0);
            assertEquals(0, panel.getCmbDisponible().getSelectedIndex());

            panel.getTabla().setRowSelectionInterval(1, 1);
            assertEquals(1, panel.getCmbDisponible().getSelectedIndex());

            // Modificar con campo vacío
            panel.getTxtTipo().setText("");
            panel.getBtnModificar().doClick();
            verify(dao, never()).actualizar(any());

            // Modificar con número inválido
            panel.getTxtTipo().setText("Casa");
            panel.getTxtIdPropietario().setText("invalido");
            panel.getBtnModificar().doClick();
            verify(dao, never()).actualizar(any());

            // Modificar fallido y exitoso
            panel.getTxtIdPropietario().setText("1");
            when(dao.actualizar(any(Propiedad.class))).thenReturn(false);
            panel.getBtnModificar().doClick();

            when(dao.actualizar(any(Propiedad.class))).thenReturn(true);
            panel.getBtnModificar().doClick();
            assertEquals("", panel.getTxtDireccion().getText());

            // Eliminar NO y luego SI
            panel.getTabla().setRowSelectionInterval(0, 0);
            pane.when(() -> JOptionPane.showConfirmDialog(any(), any(), any(), anyInt()))
                    .thenReturn(JOptionPane.NO_OPTION);
            panel.getBtnEliminar().doClick();
            verify(dao, never()).eliminar(anyInt());

            pane.when(() -> JOptionPane.showConfirmDialog(any(), any(), any(), anyInt()))
                    .thenReturn(JOptionPane.YES_OPTION);
            when(dao.eliminar(1)).thenReturn(false);
            panel.getBtnEliminar().doClick();

            when(dao.eliminar(1)).thenReturn(true);
            panel.getBtnEliminar().doClick();
            verify(dao, times(2)).eliminar(1);
        }
    }

    @Test
    void testBuscarYLimpiar() {
        when(dao.buscar("Casa")).thenReturn(List.of(
                new Propiedad(2, "Belgrano 430", "Casa", 200000.0, false, 1)
        ));

        panel.getTxtBuscar().setText("Casa");
        panel.getBtnBuscar().doClick();
        assertEquals(1, panel.getTabla().getRowCount());

        panel.getTxtBuscar().setText("");
        panel.getBtnBuscar().doClick();
        assertEquals(2, panel.getTabla().getRowCount());

        completarFormulario("Dir", "Casa", "1000", "1", 1);
        panel.getBtnLimpiar().doClick();
        assertEquals("", panel.getTxtDireccion().getText());
    }

    private void completarFormulario(String dir, String tipo, String precio, String idProp, int idxDisponible) {
        panel.getTxtDireccion().setText(dir);
        panel.getTxtTipo().setText(tipo);
        panel.getTxtPrecioMensual().setText(precio);
        panel.getTxtIdPropietario().setText(idProp);
        panel.getCmbDisponible().setSelectedIndex(idxDisponible);
    }
}
