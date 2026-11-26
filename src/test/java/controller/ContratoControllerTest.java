package controller;

import model.Contrato;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import repository.Conexion;
import repository.ContratoDAO;
import repository.TestDatabaseHelper;
import view.panels.ContratosPanel;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ContratoControllerTest {

    private ContratosPanel panel;
    private ContratoDAO dao;

    @BeforeEach
    void setUp() {
        panel = new ContratosPanel();
        dao = mock(ContratoDAO.class);
        when(dao.listar()).thenReturn(List.of(
                new Contrato(1, 2, 1, LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1), 200000.0),
                new Contrato(2, 4, 2, LocalDate.of(2025, 3, 1), LocalDate.of(2026, 3, 1), 150000.0)
        ));
        new ContratoController(panel, dao);
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testConstructorPorDefectoYCargaInicial() {
        TestDatabaseHelper.simularFalloDeConexion();
        ContratosPanel otroPanel = new ContratosPanel();
        new ContratoController(otroPanel);
        assertEquals(0, otroPanel.getTabla().getRowCount());
        assertEquals(2, panel.getTabla().getRowCount());
    }

    @Test
    void testGuardarValidacionesExitoYFallo() {
        try (MockedStatic<JOptionPane> pane = mockStatic(JOptionPane.class)) {
            // Campos vacíos
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Número inválido
            completarFormulario("2025-01-01", "2026-01-01", "no-num", "1", "2");
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Fecha inválida
            completarFormulario("fecha-invalida", "2026-01-01", "150000", "1", "2");
            panel.getBtnGuardar().doClick();
            verify(dao, never()).agregar(any());

            // Guardado fallido y luego exitoso
            completarFormulario("2025-05-01", "2026-05-01", "$ 180.000,00", "1", "3");
            when(dao.agregar(any(Contrato.class))).thenReturn(false);
            panel.getBtnGuardar().doClick();

            when(dao.agregar(any(Contrato.class))).thenReturn(true);
            panel.getBtnGuardar().doClick();
            assertEquals("", panel.getTxtMonto().getText());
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
            assertEquals("2025-01-01", panel.getTxtFechaInicio().getText());

            // Modificar con fecha inválida
            panel.getTxtFechaFin().setText("mal");
            panel.getBtnModificar().doClick();
            verify(dao, never()).actualizar(any());

            // Modificar fallido y exitoso
            panel.getTxtFechaFin().setText("2026-02-01");
            when(dao.actualizar(any(Contrato.class))).thenReturn(false);
            panel.getBtnModificar().doClick();

            when(dao.actualizar(any(Contrato.class))).thenReturn(true);
            panel.getBtnModificar().doClick();
            assertEquals("", panel.getTxtFechaInicio().getText());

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
        panel.getTxtBuscar().setText("2025-03");
        panel.getBtnBuscar().doClick();
        assertEquals(1, panel.getTabla().getRowCount());

        panel.getTxtBuscar().setText("inexistente-xyz");
        panel.getBtnBuscar().doClick();
        assertEquals(0, panel.getTabla().getRowCount());

        completarFormulario("2025-01-01", "2026-01-01", "100", "1", "1");
        panel.getBtnLimpiar().doClick();
        assertEquals("", panel.getTxtIdPropiedad().getText());
    }

    private void completarFormulario(String inicio, String fin, String monto, String idInq, String idProp) {
        panel.getTxtFechaInicio().setText(inicio);
        panel.getTxtFechaFin().setText(fin);
        panel.getTxtMonto().setText(monto);
        panel.getTxtIdInquilino().setText(idInq);
        panel.getTxtIdPropiedad().setText(idProp);
    }
}
