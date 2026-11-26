package controller;

import model.Pago;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import repository.Conexion;
import repository.PagoDAO;
import repository.TestDatabaseHelper;
import view.panels.PagosPanel;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PagoControllerTest {

    private PagosPanel panel;
    private PagoDAO dao;

    @BeforeEach
    void setUp() {
        panel = new PagosPanel();
        dao = mock(PagoDAO.class);
        when(dao.listar()).thenReturn(List.of(
                new Pago(1, "Enero 2025", 200000.0, "Pagado", LocalDate.of(2025, 1, 5), 1),
                new Pago(2, "Marzo 2025", 150000.0, "Pendiente", LocalDate.of(2025, 3, 10), 2)
        ));
        new PagoController(panel, dao);
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testConstructorPorDefectoYCargaInicial() {
        TestDatabaseHelper.simularFalloDeConexion();
        PagosPanel otroPanel = new PagosPanel();
        new PagoController(otroPanel);
        assertEquals(0, otroPanel.getTabla().getRowCount());
        assertEquals(2, panel.getTabla().getRowCount());
    }

    @Test
    void testGuardarValidacionesExitoYFallo() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            // Campos vacíos
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Monto inválido
            completarFormulario("Abril 2025", "abc", "Pagado", "2025-04-05", "1");
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Fecha inválida
            completarFormulario("Abril 2025", "200000", "Pagado", "fecha-mala", "1");
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Guardado fallido y luego exitoso
            completarFormulario("Abril 2025", "$ 200.000,00", "Pagado", "2025-04-05", "1");
            when(dao.agregar(any(Pago.class))).thenReturn(false);
            panel.getBtnGuardar().doClick();

            when(dao.agregar(any(Pago.class))).thenReturn(true);
            panel.getBtnGuardar().doClick();
            assertEquals("", panel.getTxtMes().getText());
        }
    }

    @Test
    void testSeleccionTablaModificarYEliminar() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            panel.getBtnModificar().doClick();
            panel.getBtnEliminar().doClick();
            verify(dao, never()).actualizar(any());
            verify(dao, never()).eliminar(anyInt());

            panel.getTabla().setRowSelectionInterval(0, 0);
            assertEquals("Enero 2025", panel.getTxtMes().getText());

            // Modificar con fecha inválida
            panel.getTxtFechaPago().setText("invalida");
            panel.getBtnModificar().doClick();
            verify(dao, never()).actualizar(any());

            // Modificar fallido y exitoso
            panel.getTxtFechaPago().setText("2025-01-06");
            when(dao.actualizar(any(Pago.class))).thenReturn(false);
            panel.getBtnModificar().doClick();

            when(dao.actualizar(any(Pago.class))).thenReturn(true);
            panel.getBtnModificar().doClick();
            assertEquals("", panel.getTxtMes().getText());

            // Eliminar NO y luego SI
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
    void testBuscarConFiltroYLimpiar() {
        panel.getTxtBuscar().setText("Pendiente");
        panel.getBtnBuscar().doClick();
        assertEquals(1, panel.getTabla().getRowCount());

        panel.getTxtBuscar().setText("inexistente-xyz");
        panel.getBtnBuscar().doClick();
        assertEquals(0, panel.getTabla().getRowCount());

        completarFormulario("Mayo 2025", "100", "Pagado", "2025-05-01", "1");
        panel.getBtnLimpiar().doClick();
        assertEquals("", panel.getTxtEstado().getText());
    }

    private void completarFormulario(String mes, String monto, String estado, String fecha, String idContrato) {
        panel.getTxtMes().setText(mes);
        panel.getTxtMonto().setText(monto);
        panel.getTxtEstado().setText(estado);
        panel.getTxtFechaPago().setText(fecha);
        panel.getTxtIdContrato().setText(idContrato);
    }
}
