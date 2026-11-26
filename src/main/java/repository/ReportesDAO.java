package repository;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportesDAO {

    private static final Color PDF_FONDO_OSCURO = new Color(11, 18, 25);
    private static final Color PDF_CARD_OSCURA = new Color(20, 28, 38);
    private static final Color PDF_BORDE_OSCURO = new Color(45, 55, 65);
    private static final Color PDF_ORO = new Color(212, 175, 55);
    private static final Color PDF_VERDE = new Color(22, 163, 74);
    private static final Color PDF_ROJO = new Color(220, 38, 38);
    private static final Color PDF_AZUL = new Color(37, 99, 235);
    private static final Color PDF_NARANJA = new Color(234, 88, 12);

    // ── 1. Resumen general ──────────────────────────────────────────────────
    public Map<String, String> obtenerResumenGeneral() {
        Map<String, String> datos = new LinkedHashMap<>();
        String sql = """
            SELECT
                (SELECT COUNT(*) FROM contratos)                             AS total_contratos,
                (SELECT COUNT(*) FROM pagos)                                 AS total_pagos,
                (SELECT COUNT(*) FROM pagos WHERE estado = 'Pagado')        AS pagos_al_dia,
                (SELECT COUNT(*) FROM pagos WHERE estado = 'Pendiente')     AS pagos_pendientes,
                (SELECT COALESCE(SUM(monto), 0) FROM pagos WHERE estado = 'Pagado') AS total_recaudado,
                (SELECT COALESCE(SUM(monto), 0) FROM pagos WHERE estado = 'Pendiente') AS total_deuda,
                (SELECT COUNT(*) FROM propiedades WHERE disponible = TRUE)     AS propiedades_libres,
                (SELECT COUNT(*) FROM propiedades WHERE disponible = FALSE)    AS propiedades_ocupadas
            """;
        try (Connection conn = Conexion.getConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                datos.put("Contratos activos",      rs.getString("total_contratos"));
                datos.put("Total de pagos",         rs.getString("total_pagos"));
                datos.put("Pagos al día",           rs.getString("pagos_al_dia"));
                datos.put("Pagos pendientes",       rs.getString("pagos_pendientes"));
                datos.put("Total recaudado ($)",    formatearMonto(rs.getDouble("total_recaudado")));
                datos.put("Deuda pendiente ($)",    formatearMonto(rs.getDouble("total_deuda")));
                datos.put("Propiedades libres",     rs.getString("propiedades_libres"));
                datos.put("Propiedades ocupadas",   rs.getString("propiedades_ocupadas"));
            }
        } catch (Exception e) {
            System.out.println("Error resumen: " + e.getMessage());
        }
        return datos;
    }

    // ── 2. Reporte: Pagos por contrato ──────────────────────────────────────
    public List<Object[]> obtenerPagosPorContrato() {
        List<Object[]> filas = new ArrayList<>();
        String sql = """
            SELECT
                c.id                                     AS id_contrato,
                CONCAT(inq.nombre, ' ', inq.apellido)    AS inquilino,
                p.direccion                              AS propiedad,
                COUNT(pg.id)                             AS total_pagos,
                SUM(CASE WHEN pg.estado='Pagado'    THEN 1 ELSE 0 END) AS pagados,
                SUM(CASE WHEN pg.estado='Pendiente' THEN 1 ELSE 0 END) AS pendientes,
                COALESCE(SUM(pg.monto), 0)               AS total_monto,
                c.fecha_inicio,
                c.fecha_fin
            FROM contratos c
            JOIN inquilinos inq ON c.id_inquilino = inq.id
            JOIN propiedades p   ON c.id_propiedad  = p.id
            LEFT JOIN pagos pg   ON pg.id_contrato  = c.id
            GROUP BY c.id, inq.nombre, inq.apellido, p.direccion, c.fecha_inicio, c.fecha_fin
            ORDER BY c.id
            """;
        try (Connection conn = Conexion.getConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getInt("id_contrato"),
                    rs.getString("inquilino"),
                    rs.getString("propiedad"),
                    rs.getInt("total_pagos"),
                    rs.getInt("pagados"),
                    rs.getInt("pendientes"),
                    formatearMonto(rs.getDouble("total_monto")),
                    rs.getDate("fecha_inicio"),
                    rs.getDate("fecha_fin")
                });
            }
        } catch (Exception e) {
            System.out.println("Error reporte pagos: " + e.getMessage());
        }
        return filas;
    }

    // ── 3. Detalle: pagos de UN contrato específico ─────────────────────────
    public List<Object[]> obtenerDetallesPagos(int idContrato) {
        List<Object[]> filas = new ArrayList<>();
        String sql = """
            SELECT id, mes, monto, estado, fecha_pago
            FROM pagos
            WHERE id_contrato = ?
            ORDER BY fecha_pago
            """;
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idContrato);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("mes"),
                        formatearMonto(rs.getDouble("monto")),
                        rs.getString("estado"),
                        rs.getDate("fecha_pago")
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Error detalle pagos: " + e.getMessage());
        }
        return filas;
    }

    // ── 4. Exportar texto plano mejorado (.txt) ─────────────────────────────
    public String generarTextoReporte(List<Object[]> filas) {
        return generarTextoReporte(Map.of(), filas);
    }

    public String generarTextoReporte(Map<String, String> resumen, List<Object[]> filas) {
        StringBuilder sb = new StringBuilder();
        String fechaGeneracion = obtenerFechaGeneracion();

        sb.append("╔════════════════════════════════════════════════════════════════════════════════════════════════════════╗\n");
        sb.append("║                        INMOBILIARIA — REPORTE EJECUTIVO DE PAGOS POR CONTRATO                         ║\n");
        sb.append("║  Fecha de emisión: ").append(String.format("%-83s", fechaGeneracion)).append("║\n");
        sb.append("╚════════════════════════════════════════════════════════════════════════════════════════════════════════╝\n\n");

        if (resumen != null && !resumen.isEmpty()) {
            sb.append("── RESUMEN FINANCIERO Y OPERATIVO ────────────────────────────────────────────────────────────────────────\n");
            for (Map.Entry<String, String> entry : resumen.entrySet()) {
                sb.append(String.format("  • %-26s : %s\n", entry.getKey(), entry.getValue()));
            }
            sb.append("\n");
        }

        sb.append("── DETALLE POR CONTRATO ──────────────────────────────────────────────────────────────────────────────────\n");
        String fmt = "%-5s %-22s %-25s %-23s %-7s %-7s %-7s %-11s %-14s\n";
        sb.append(String.format(fmt, "ID", "Inquilino", "Propiedad", "Vigencia", "Pagos", "Al día", "Pend.", "Estado", "Monto Total"));
        sb.append("─".repeat(126)).append("\n");

        for (Object[] f : filas) {
            int pendientes = f[5] instanceof Number n ? n.intValue() : 0;
            String estado = pendientes > 0 ? "CON DEUDA" : "AL DÍA";
            String vigencia = formatearVigencia(f);
            sb.append(String.format(fmt,
                    "#" + f[0],
                    truncar(String.valueOf(f[1]), 22),
                    truncar(String.valueOf(f[2]), 25),
                    vigencia,
                    f[3],
                    f[4],
                    f[5],
                    estado,
                    f[6]));
        }

        sb.append("═".repeat(126)).append("\n");
        sb.append("  Total de contratos listados: ").append(filas.size()).append("  |  Sistema de Gestión Inmobiliaria (UNViMe)\n");
        return sb.toString();
    }

    // ── 5. Exportar Reporte Web Ejecutivo (.html) ───────────────────────────
    public String generarHtmlReporte(Map<String, String> resumen, List<Object[]> filas) {
        String fechaGeneracion = obtenerFechaGeneracion();
        StringBuilder html = new StringBuilder();

        html.append("""
            <!DOCTYPE html>
            <html lang="es">
            <head>
                <meta charset="UTF-8">
                <title>Reporte Ejecutivo — Gestor de Alquileres</title>
                <style>
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    body {
                        font-family: 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                        background-color: #0b1219;
                        color: #f1f5f9;
                        padding: 32px;
                    }
                    .contenedor { max-width: 1180px; margin: 0 auto; }
                    .banner {
                        background: linear-gradient(135deg, #141c26 0%, #0f1620 100%);
                        border: 1px solid #2d3741;
                        border-top: 4px solid #d4af37;
                        border-radius: 6px;
                        padding: 24px 28px;
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-bottom: 24px;
                    }
                    .marca { color: #d4af37; font-size: 12px; font-weight: 700; letter-spacing: 3px; margin-bottom: 6px; }
                    .titulo { font-size: 26px; font-weight: 700; color: #ffffff; }
                    .subtitulo { font-size: 13px; color: #aab4be; margin-top: 4px; }
                    .btn-imprimir {
                        background-color: #d4af37;
                        color: #000000;
                        border: none;
                        padding: 10px 20px;
                        font-weight: 700;
                        font-size: 12px;
                        letter-spacing: 0.8px;
                        cursor: pointer;
                        border-radius: 4px;
                    }
                    .btn-imprimir:hover { background-color: #e8c552; }
                    .kpis {
                        display: grid;
                        grid-template-columns: repeat(4, 1fr);
                        gap: 12px;
                        margin-bottom: 26px;
                    }
                    .kpi-card {
                        background-color: #141c26;
                        border: 1px solid #2d3741;
                        border-radius: 5px;
                        padding: 14px 16px;
                    }
                    .kpi-valor { font-size: 20px; font-weight: 700; margin-bottom: 4px; color: #d4af37; }
                    .kpi-label { font-size: 11px; font-weight: 700; color: #aab4be; text-transform: uppercase; }
                    .card-tabla {
                        background-color: #141c26;
                        border: 1px solid #2d3741;
                        border-radius: 6px;
                        overflow: hidden;
                    }
                    .seccion-titulo {
                        padding: 16px 22px;
                        border-bottom: 1px solid #2d3741;
                        color: #d4af37;
                        font-weight: 700;
                        font-size: 15px;
                    }
                    table { width: 100%; border-collapse: collapse; font-size: 13px; }
                    th {
                        background-color: #0f1419;
                        color: #d4af37;
                        text-align: left;
                        padding: 13px 16px;
                        font-size: 11px;
                        text-transform: uppercase;
                        letter-spacing: 0.6px;
                        border-bottom: 2px solid #2d3741;
                    }
                    td {
                        padding: 12px 16px;
                        border-bottom: 1px solid #232d38;
                        color: #e2e8f0;
                    }
                    tr:hover td { background-color: #1b2634; }
                    .badge {
                        display: inline-block;
                        padding: 4px 10px;
                        border-radius: 12px;
                        font-size: 11px;
                        font-weight: 700;
                    }
                    .badge-ok { background-color: rgba(34, 197, 94, 0.18); color: #4ade80; border: 1px solid #22c55e; }
                    .badge-deuda { background-color: rgba(239, 68, 68, 0.18); color: #f87171; border: 1px solid #ef4444; }
                    .footer {
                        margin-top: 18px;
                        display: flex;
                        justify-content: space-between;
                        font-size: 12px;
                        color: #94a3b8;
                    }
                    @media print {
                        body { background-color: #ffffff; color: #0f172a; padding: 0; }
                        .btn-imprimir { display: none; }
                        .banner, .kpi-card, .card-tabla { background: #ffffff; border-color: #cbd5e1; }
                        .titulo, td { color: #0f172a; }
                        th { background-color: #f1f5f9; color: #0f172a; }
                    }
                </style>
            </head>
            <body>
            <div class="contenedor">
                <div class="banner">
                    <div>
                        <div class="marca">⌂ INMOBILIARIA — UNViMe</div>
                        <div class="titulo">Reporte Ejecutivo de Pagos por Contrato</div>
                        <div class="subtitulo">Generado el\s""").append(escaparHtml(fechaGeneracion)).append("""
                        </div>
                    </div>
                    <button class="btn-imprimir" onclick="window.print()">IMPRIMIR / GUARDAR PDF</button>
                </div>
            """);

        if (resumen != null && !resumen.isEmpty()) {
            html.append("<div class=\"kpis\">\n");
            for (Map.Entry<String, String> e : resumen.entrySet()) {
                String colorHex = elegirColorHexKpi(e.getKey());
                html.append("  <div class=\"kpi-card\">")
                    .append("<div class=\"kpi-valor\" style=\"color:").append(colorHex).append("\">")
                    .append(escaparHtml(e.getValue())).append("</div>")
                    .append("<div class=\"kpi-label\">").append(escaparHtml(e.getKey())).append("</div>")
                    .append("</div>\n");
            }
            html.append("</div>\n");
        }

        html.append("""
                <div class="card-tabla">
                    <div class="seccion-titulo">Detalle de Contratos y Estado de Cobranza</div>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Inquilino</th>
                                <th>Propiedad</th>
                                <th>Vigencia</th>
                                <th>Pagos</th>
                                <th>Al Día</th>
                                <th>Pendientes</th>
                                <th>Estado</th>
                                <th>Monto Total</th>
                            </tr>
                        </thead>
                        <tbody>
            """);

        for (Object[] f : filas) {
            int pendientes = f[5] instanceof Number n ? n.intValue() : 0;
            String badgeClass = pendientes > 0 ? "badge badge-deuda" : "badge badge-ok";
            String badgeTexto = pendientes > 0 ? "CON DEUDA" : "AL DÍA";

            html.append("<tr>")
                .append("<td><strong>#").append(escaparHtml(String.valueOf(f[0]))).append("</strong></td>")
                .append("<td>").append(escaparHtml(String.valueOf(f[1]))).append("</td>")
                .append("<td>").append(escaparHtml(String.valueOf(f[2]))).append("</td>")
                .append("<td>").append(escaparHtml(formatearVigencia(f))).append("</td>")
                .append("<td>").append(escaparHtml(String.valueOf(f[3]))).append("</td>")
                .append("<td style=\"color:#4ade80;font-weight:700\">").append(escaparHtml(String.valueOf(f[4]))).append("</td>")
                .append("<td style=\"color:").append(pendientes > 0 ? "#f87171" : "#4ade80").append(";font-weight:700\">")
                .append(escaparHtml(String.valueOf(f[5]))).append("</td>")
                .append("<td><span class=\"").append(badgeClass).append("\">").append(badgeTexto).append("</span></td>")
                .append("<td><strong>").append(escaparHtml(String.valueOf(f[6]))).append("</strong></td>")
                .append("</tr>\n");
        }

        html.append("""
                        </tbody>
                    </table>
                </div>
                <div class="footer">
                    <span>Total de contratos listados:\s""").append(filas.size()).append("""
                    </span>
                    <span>Sistema de Gestión Inmobiliaria — Programación II (UNViMe)</span>
                </div>
            </div>
            </body>
            </html>
            """);
        return html.toString();
    }

    // ── 6. Exportar Planilla CSV (.csv compatible con Excel) ────────────────
    public String generarCsvReporte(Map<String, String> resumen, List<Object[]> filas) {
        StringBuilder csv = new StringBuilder("\uFEFF"); // BOM UTF-8 para Excel
        csv.append("REPORTE EJECUTIVO DE PAGOS POR CONTRATO - INMOBILIARIA\n");
        csv.append("Fecha de emision;").append(obtenerFechaGeneracion()).append("\n\n");

        if (resumen != null && !resumen.isEmpty()) {
            csv.append("Indicador;Valor\n");
            for (Map.Entry<String, String> e : resumen.entrySet()) {
                csv.append(escaparCsv(e.getKey())).append(";").append(escaparCsv(e.getValue())).append("\n");
            }
            csv.append("\n");
        }

        csv.append("ID Contrato;Inquilino;Propiedad;Fecha Inicio;Fecha Fin;Total Pagos;Pagos al Dia;Pagos Pendientes;Estado;Monto Total\n");
        for (Object[] f : filas) {
            int pendientes = f[5] instanceof Number n ? n.intValue() : 0;
            String estado = pendientes > 0 ? "CON DEUDA" : "AL DIA";
            String inicio = f.length > 7 && f[7] != null ? f[7].toString() : "-";
            String fin = f.length > 8 && f[8] != null ? f[8].toString() : "-";

            csv.append(f[0]).append(";")
               .append(escaparCsv(String.valueOf(f[1]))).append(";")
               .append(escaparCsv(String.valueOf(f[2]))).append(";")
               .append(escaparCsv(inicio)).append(";")
               .append(escaparCsv(fin)).append(";")
               .append(f[3]).append(";")
               .append(f[4]).append(";")
               .append(f[5]).append(";")
               .append(estado).append(";")
               .append(escaparCsv(String.valueOf(f[6]))).append("\n");
        }
        return csv.toString();
    }

    // ── 7. Exportar Documento PDF (.pdf con OpenPDF) ────────────────────────
    public void exportarPdfReporte(File archivo, Map<String, String> resumen, List<Object[]> filas) throws IOException {
        Document doc = new Document(PageSize.A4.rotate(), 30, 30, 28, 28);
        try (FileOutputStream fos = new FileOutputStream(archivo)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            // 1. Banner superior Dark Luxury
            Font fontMarca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, PDF_ORO);
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.WHITE);
            Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(180, 190, 200));

            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            banner.setSpacingAfter(14f);

            PdfPCell cellBanner = new PdfPCell();
            cellBanner.setBackgroundColor(PDF_FONDO_OSCURO);
            cellBanner.setBorder(Rectangle.BOTTOM);
            cellBanner.setBorderColorBottom(PDF_ORO);
            cellBanner.setBorderWidthBottom(3f);
            cellBanner.setPadding(16f);

            Paragraph pMarca = new Paragraph("INMOBILIARIA — SISTEMA DE GESTIÓN DE ALQUILERES", fontMarca);
            Paragraph pTitulo = new Paragraph("Reporte Ejecutivo de Pagos por Contrato", fontTitulo);
            pTitulo.setSpacingBefore(3f);
            Paragraph pSub = new Paragraph("Emitido el " + obtenerFechaGeneracion() + "  |  Universidad Nacional de Villa Mercedes (UNViMe)", fontSub);
            pSub.setSpacingBefore(4f);

            cellBanner.addElement(pMarca);
            cellBanner.addElement(pTitulo);
            cellBanner.addElement(pSub);
            banner.addCell(cellBanner);
            doc.add(banner);

            // 2. Grilla de KPIs (si hay datos de resumen)
            if (resumen != null && !resumen.isEmpty()) {
                PdfPTable kpiGrid = new PdfPTable(4);
                kpiGrid.setWidthPercentage(100);
                kpiGrid.setSpacingAfter(16f);

                Font fontKpiLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, new Color(170, 180, 190));

                for (Map.Entry<String, String> entry : resumen.entrySet()) {
                    PdfPCell card = new PdfPCell();
                    card.setBackgroundColor(PDF_CARD_OSCURA);
                    card.setBorderColor(PDF_BORDE_OSCURO);
                    card.setBorderWidth(1f);
                    card.setPadding(10f);

                    Font fontKpiValor = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, elegirColorPdfKpi(entry.getKey()));
                    Paragraph pVal = new Paragraph(entry.getValue(), fontKpiValor);
                    Paragraph pLbl = new Paragraph(entry.getKey().toUpperCase(Locale.ROOT), fontKpiLabel);
                    pLbl.setSpacingBefore(3f);

                    card.addElement(pVal);
                    card.addElement(pLbl);
                    kpiGrid.addCell(card);
                }
                doc.add(kpiGrid);
            }

            // 3. Tabla principal de contratos
            PdfPTable tabla = new PdfPTable(new float[]{1.0f, 3.0f, 3.3f, 2.8f, 1.2f, 1.2f, 1.2f, 1.8f, 2.2f});
            tabla.setWidthPercentage(100);
            tabla.setHeaderRows(1);

            String[] columnas = {"ID", "INQUILINO", "PROPIEDAD", "VIGENCIA", "PAGOS", "AL DÍA", "PEND.", "ESTADO", "MONTO TOTAL"};
            Font fontHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, PDF_ORO);

            for (String col : columnas) {
                PdfPCell th = new PdfPCell(new Phrase(col, fontHeader));
                th.setBackgroundColor(PDF_FONDO_OSCURO);
                th.setBorderColor(PDF_BORDE_OSCURO);
                th.setBorderColorBottom(PDF_ORO);
                th.setBorderWidthBottom(1.5f);
                th.setPadding(9f);
                th.setHorizontalAlignment(Element.ALIGN_CENTER);
                tabla.addCell(th);
            }

            Font fontCelda = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(15, 23, 42));
            Font fontCeldaBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(15, 23, 42));
            Font fontEstadoOk = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, PDF_VERDE);
            Font fontEstadoDeuda = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, PDF_ROJO);

            for (int i = 0; i < filas.size(); i++) {
                Object[] f = filas.get(i);
                Color bgFila = (i % 2 == 0) ? Color.WHITE : new Color(241, 245, 249);
                int pendientes = f[5] instanceof Number n ? n.intValue() : 0;

                agregarCeldaPdf(tabla, "#" + f[0], fontCeldaBold, bgFila, Element.ALIGN_CENTER);
                agregarCeldaPdf(tabla, String.valueOf(f[1]), fontCelda, bgFila, Element.ALIGN_LEFT);
                agregarCeldaPdf(tabla, String.valueOf(f[2]), fontCelda, bgFila, Element.ALIGN_LEFT);
                agregarCeldaPdf(tabla, formatearVigencia(f), fontCelda, bgFila, Element.ALIGN_CENTER);
                agregarCeldaPdf(tabla, String.valueOf(f[3]), fontCelda, bgFila, Element.ALIGN_CENTER);
                agregarCeldaPdf(tabla, String.valueOf(f[4]), fontEstadoOk, bgFila, Element.ALIGN_CENTER);
                agregarCeldaPdf(tabla, String.valueOf(f[5]), pendientes > 0 ? fontEstadoDeuda : fontEstadoOk, bgFila, Element.ALIGN_CENTER);
                agregarCeldaPdf(tabla, pendientes > 0 ? "CON DEUDA" : "AL DÍA", pendientes > 0 ? fontEstadoDeuda : fontEstadoOk, bgFila, Element.ALIGN_CENTER);
                agregarCeldaPdf(tabla, String.valueOf(f[6]), fontCeldaBold, bgFila, Element.ALIGN_RIGHT);
            }

            doc.add(tabla);

            // 4. Pie de página
            Font fontPie = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, new Color(100, 116, 139));
            Paragraph pie = new Paragraph(
                    "Total de contratos listados: " + filas.size() + "   •   Reporte generado por Gestor de Alquileres (Programación II — UNViMe)",
                    fontPie
            );
            pie.setSpacingBefore(12f);
            doc.add(pie);
            doc.close();
        }
    }

    private void agregarCeldaPdf(PdfPTable tabla, String texto, Font fuente, Color fondo, int alineacion) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fuente));
        cell.setBackgroundColor(fondo);
        cell.setBorderColor(new Color(203, 213, 225));
        cell.setPadding(8f);
        cell.setHorizontalAlignment(alineacion);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        tabla.addCell(cell);
    }

    private String obtenerFechaGeneracion() {
        ZonedDateTime ahora = ZonedDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy, HH:mm:ss", Locale.forLanguageTag("es-AR"));
        return ahora.format(formateador);
    }

    private String formatearVigencia(Object[] f) {
        String inicio = f.length > 7 && f[7] != null ? f[7].toString() : "-";
        String fin = f.length > 8 && f[8] != null ? f[8].toString() : "-";
        return inicio + " al " + fin;
    }

    private Color elegirColorPdfKpi(String clave) {
        if (clave.contains("recaudado")) return new Color(74, 222, 128);
        if (clave.contains("pendient") || clave.contains("Deuda")) return new Color(248, 113, 113);
        if (clave.contains("libres")) return new Color(96, 165, 250);
        if (clave.contains("ocupadas")) return new Color(251, 146, 60);
        return PDF_ORO;
    }

    private String elegirColorHexKpi(String clave) {
        if (clave.contains("recaudado")) return "#22c55e";
        if (clave.contains("pendient") || clave.contains("Deuda")) return "#ef4444";
        if (clave.contains("libres")) return "#60a5fa";
        if (clave.contains("ocupadas")) return "#fb923c";
        return "#d4af37";
    }

    private String escaparHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String escaparCsv(String s) {
        if (s.contains(";") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String formatearMonto(double monto) {
        NumberFormat formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-AR"));
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return "$ " + formato.format(monto);
    }

    private String truncar(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
