package repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ReportesDAOTest {

    private ReportesDAO dao;

    @BeforeEach
    void setUp() {
        TestDatabaseHelper.inicializarBaseEnMemoria();
        dao = new ReportesDAO();
    }

    @AfterEach
    void tearDown() {
        Conexion.restaurarConfiguracion();
    }

    @Test
    void testObtenerResumenGeneral() {
        Map<String, String> resumen = dao.obtenerResumenGeneral();

        assertEquals(8, resumen.size());
        assertEquals("2", resumen.get("Contratos activos"));
        assertEquals("5", resumen.get("Total de pagos"));
        assertEquals("3", resumen.get("Pagos al día"));
        assertEquals("2", resumen.get("Pagos pendientes"));
        assertEquals("$ 550.000,00", resumen.get("Total recaudado ($)"));
        assertEquals("$ 350.000,00", resumen.get("Deuda pendiente ($)"));
        assertEquals("3", resumen.get("Propiedades libres"));
        assertEquals("2", resumen.get("Propiedades ocupadas"));
    }

    @Test
    void testObtenerPagosPorContratoYDetalles() {
        List<Object[]> porContrato = dao.obtenerPagosPorContrato();
        assertEquals(2, porContrato.size());

        Object[] contrato1 = porContrato.get(0);
        assertEquals(1, contrato1[0]);
        assertEquals("Marcos Rodriguez", contrato1[1]);
        assertEquals("Belgrano 430", contrato1[2]);
        assertEquals(3, contrato1[3]); // total pagos
        assertEquals(2, contrato1[4]); // pagados
        assertEquals(1, contrato1[5]); // pendientes
        assertEquals("$ 600.000,00", contrato1[6]);

        List<Object[]> detalles = dao.obtenerDetallesPagos(1);
        assertEquals(3, detalles.size());
        assertEquals("Enero 2025", detalles.get(0)[1]);
        assertEquals("$ 200.000,00", detalles.get(0)[2]);

        assertTrue(dao.obtenerDetallesPagos(999).isEmpty());
    }

    @Test
    void testGenerarTextoReporteIncluyendoResumenYTruncado() {
        Map<String, String> resumen = dao.obtenerResumenGeneral();
        List<Object[]> filas = List.of(
                new Object[]{1, "Marcos Rodriguez", "Belgrano 430", 3, 2, 0, "$ 600.000,00", Date.valueOf("2025-01-01"), Date.valueOf("2026-01-01")},
                new Object[]{2, "Nombre Extremadamente Largo Para Truncar", "Direccion Sumamente Extensa Del Inmueble 1234", 2, 1, 1, "$ 300.000,00"}
        );

        String reporteSimple = dao.generarTextoReporte(filas);
        assertTrue(reporteSimple.contains("REPORTE EJECUTIVO DE PAGOS POR CONTRATO"));
        assertTrue(reporteSimple.contains("Marcos Rodriguez"));
        assertTrue(reporteSimple.contains("AL DÍA"));
        assertTrue(reporteSimple.contains("CON DEUDA"));
        assertTrue(reporteSimple.contains("…"));

        String reporteConResumen = dao.generarTextoReporte(resumen, filas);
        assertTrue(reporteConResumen.contains("RESUMEN FINANCIERO Y OPERATIVO"));
        assertTrue(reporteConResumen.contains("Total recaudado ($)"));
    }

    @Test
    void testGenerarHtmlYCsvReporte() {
        Map<String, String> resumen = dao.obtenerResumenGeneral();
        List<Object[]> filas = List.of(
                new Object[]{1, "Marcos & Sofia", "Calle \"Real\"; 123", 3, 3, 0, "$ 600.000,00", Date.valueOf("2025-01-01"), Date.valueOf("2026-01-01")},
                new Object[]{2, "Valeria Nunez", "Mitre 88", 2, 1, 1, "$ 300.000,00", null, null}
        );

        String html = dao.generarHtmlReporte(resumen, filas);
        assertTrue(html.contains("<!DOCTYPE html>"));
        assertTrue(html.contains("Marcos &amp; Sofia"));
        assertTrue(html.contains("AL DÍA"));
        assertTrue(html.contains("CON DEUDA"));

        String csv = dao.generarCsvReporte(resumen, filas);
        assertTrue(csv.contains("REPORTE EJECUTIVO DE PAGOS POR CONTRATO"));
        assertTrue(csv.contains("\"Calle \"\"Real\"\"; 123\""));
        assertTrue(csv.contains("CON DEUDA"));
        assertTrue(csv.contains("AL DIA"));
    }

    @Test
    void testExportarPdfReporte(@TempDir Path tempDir) throws Exception {
        Map<String, String> resumen = dao.obtenerResumenGeneral();
        List<Object[]> filas = dao.obtenerPagosPorContrato();
        File pdfFile = tempDir.resolve("reporte_test.pdf").toFile();

        dao.exportarPdfReporte(pdfFile, resumen, filas);

        assertTrue(pdfFile.exists());
        byte[] bytes = Files.readAllBytes(pdfFile.toPath());
        assertTrue(bytes.length > 500);
        String header = new String(bytes, 0, 4);
        assertEquals("%PDF", header);
    }

    @Test
    void testManejoDeErroresDeConexion() {
        TestDatabaseHelper.simularFalloDeConexion();

        assertTrue(dao.obtenerResumenGeneral().isEmpty());
        assertTrue(dao.obtenerPagosPorContrato().isEmpty());
        assertTrue(dao.obtenerDetallesPagos(1).isEmpty());
    }
}
