package view.panels;

import view.dialogs.ReporteDetalleDialog;
import view.components.ScrollPaneModerno;
import view.components.BotonEstilizado;
import view.components.EstilizadorDialogos;
import view.components.EstilizadorTabla;
import view.components.PanelFondoImagen;
import repository.ReportesDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Panel de Reportes — estilo Dark Luxury idéntico al resto de la app.
 *
 * Secciones:
 *  • KPIs / tarjetas de resumen en la parte superior
 *  • Tabla: "Reporte de Pagos por Contrato"
 *  • Doble clic en una fila → ReporteDetalleDialog (detalle de pagos)
 *  • Botón "EXPORTAR" → guarda un .txt en el escritorio
 */
public class ReportesPanel extends PanelFondoImagen {

    // ── Paleta ───────────────────────────────────────────────────────────────
    private final Color COLOR_FONDO     = new Color(11, 18, 25);
    private final Color COLOR_CARD      = new Color(20, 28, 38);
    private final Color COLOR_ACCENTO   = new Color(212, 175, 55);
    private final Color COLOR_SIDEBAR   = new Color(20, 25, 30);
    private final Color COLOR_BORDE     = new Color(45, 55, 65);
    private final Color COLOR_TEXTO_SEC = new Color(170, 180, 190);

    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private List<Object[]> filasActuales;

    private final ReportesDAO dao = new ReportesDAO();

    public ReportesPanel() {
        super(new BorderLayout(0, 14), new Color(5, 10, 18, 215));
        setBackground(COLOR_FONDO);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, COLOR_ACCENTO),
            new EmptyBorder(16, 24, 16, 24)
        ));

        add(crearHeader(),  BorderLayout.NORTH);
        add(crearCuerpo(),  BorderLayout.CENTER);
        add(crearFooter(),  BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HEADER: título + KPIs
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel crearHeader() {
    JPanel header = new JPanel(new BorderLayout(0, 12));
    header.setOpaque(false);

    // Títulos
    JPanel panelTitulos = new JPanel();
    panelTitulos.setOpaque(false);
    panelTitulos.setLayout(new BoxLayout(panelTitulos, BoxLayout.Y_AXIS));

    JLabel lblTitulo = new JLabel("Reportes");
    lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
    lblTitulo.setForeground(Color.WHITE);

    JLabel lblSub = new JLabel("Resumen financiero y detalle de contratos");
    lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
    lblSub.setForeground(COLOR_TEXTO_SEC);

    panelTitulos.add(lblTitulo);
    panelTitulos.add(Box.createVerticalStrut(3));
    panelTitulos.add(lblSub);
    header.add(panelTitulos, BorderLayout.NORTH);

    // KPIs en 2 filas de 4
    Map<String, String> resumen = dao.obtenerResumenGeneral();
    JPanel kpiWrapper = new JPanel(new GridLayout(2, 4, 10, 8));
    kpiWrapper.setOpaque(false);

    for (Map.Entry<String, String> e : resumen.entrySet()) {
        kpiWrapper.add(crearKpiCard(e.getKey(), e.getValue(), elegirColorKpi(e.getKey())));
    }
    header.add(kpiWrapper, BorderLayout.CENTER);

    return header;
}

    private Color elegirColorKpi(String clave) {
        if (clave.contains("recaudado"))  return new Color(34, 197, 94);
        if (clave.contains("pendient") || clave.contains("Deuda")) return new Color(239, 68, 68);
        if (clave.contains("libres"))     return new Color(96, 165, 250);
        if (clave.contains("ocupadas"))   return new Color(251, 146, 60);
        return COLOR_ACCENTO;
    }

  private JPanel crearKpiCard(String label, String valor, Color colorValor) {
    JPanel card = new JPanel(new BorderLayout(0, 4));
    card.setBackground(COLOR_CARD);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(COLOR_BORDE),
        new EmptyBorder(8, 12, 8, 12)
    ));
    card.setToolTipText(label + ": " + valor);

    JLabel lblValor = new JLabel(valor);
    lblValor.setFont(new Font("SansSerif", Font.BOLD, 18));
    lblValor.setForeground(colorValor);

    JLabel lblLabel = new JLabel(label.toUpperCase());
    lblLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
    lblLabel.setForeground(COLOR_TEXTO_SEC);

    card.add(lblValor, BorderLayout.NORTH);
    card.add(lblLabel, BorderLayout.CENTER);
    return card;
}

    // ─────────────────────────────────────────────────────────────────────────
    // CUERPO: tabla de reporte
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 10));
        cuerpo.setOpaque(false);

        // Sub-header de la sección tabla
        JPanel subHeader = new JPanel(new BorderLayout());
        subHeader.setOpaque(false);

        JLabel lblSeccion = new JLabel("Pagos por Contrato");
        lblSeccion.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSeccion.setForeground(COLOR_ACCENTO);
        subHeader.add(lblSeccion, BorderLayout.WEST);

        JLabel lblHint = new JLabel("Doble clic en una fila para ver el detalle");
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblHint.setForeground(COLOR_TEXTO_SEC);
        subHeader.add(lblHint, BorderLayout.EAST);

        cuerpo.add(subHeader, BorderLayout.NORTH);

        // Tabla
        modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Inquilino", "Propiedad",
                         "Total Pagos", "Pagados", "Pendientes", "Monto Total",
                         "Fecha Inicio", "Fecha Fin"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modeloTabla);
        EstilizadorTabla.apply(tabla);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // Renderer para columna "Pendientes"
        tabla.getColumnModel().getColumn(5).setCellRenderer(
            new PendientesRenderer()
        );

        // Doble clic → detalle
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirDetalle();
                }
            }
        });

        JScrollPane scroll = new ScrollPaneModerno(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        scroll.getViewport().setBackground(COLOR_CARD);
        cuerpo.add(scroll, BorderLayout.CENTER);

        cargarTabla();
        return cuerpo;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FOOTER: botones
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel crearFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton btnActualizar = crearBoton("ACTUALIZAR", COLOR_SIDEBAR, Color.WHITE);
        JButton btnDetalle    = crearBoton("VER DETALLE", new Color(45, 55, 70), Color.WHITE);
        JButton btnExportar   = crearBoton("EXPORTAR REPORTE", COLOR_ACCENTO, Color.BLACK);

        btnActualizar.addActionListener(e -> cargarTabla());

        btnDetalle.addActionListener(e -> abrirDetalle());

        btnExportar.addActionListener(e -> exportarReporte());

        footer.add(btnActualizar);
        footer.add(btnDetalle);
        footer.add(btnExportar);
        return footer;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LÓGICA
    // ─────────────────────────────────────────────────────────────────────────
    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        filasActuales = dao.obtenerPagosPorContrato();
        for (Object[] f : filasActuales) {
            modeloTabla.addRow(f);
        }
    }

    private void abrirDetalle() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                "Seleccioná un contrato de la tabla primero.",
                "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int idContrato    = (int) modeloTabla.getValueAt(fila, 0);
        String inquilino  = modeloTabla.getValueAt(fila, 1).toString();
        String propiedad  = modeloTabla.getValueAt(fila, 2).toString();

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        ReporteDetalleDialog dialog =
            new ReporteDetalleDialog(owner, idContrato, inquilino, propiedad);
        dialog.setVisible(true);
    }

    private void exportarReporte() {
        if (filasActuales == null || filasActuales.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }

        String nombreBase = "reporte_inmobiliaria_"
                + new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date());

        JFileChooser chooser = EstilizadorDialogos.crearFileChooserEstilizado(
                "Exportar reporte ejecutivo",
                new java.io.File(nombreBase + ".pdf")
        );

        javax.swing.filechooser.FileNameExtensionFilter filtroPdf =
                new javax.swing.filechooser.FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf");
        javax.swing.filechooser.FileNameExtensionFilter filtroHtml =
                new javax.swing.filechooser.FileNameExtensionFilter("Reporte Web Ejecutivo (*.html)", "html");
        javax.swing.filechooser.FileNameExtensionFilter filtroCsv =
                new javax.swing.filechooser.FileNameExtensionFilter("Planilla Excel / CSV (*.csv)", "csv");
        javax.swing.filechooser.FileNameExtensionFilter filtroTxt =
                new javax.swing.filechooser.FileNameExtensionFilter("Archivo de texto (*.txt)", "txt");

        chooser.setAcceptAllFileFilterUsed(false);
        chooser.addChoosableFileFilter(filtroPdf);
        chooser.addChoosableFileFilter(filtroHtml);
        chooser.addChoosableFileFilter(filtroCsv);
        chooser.addChoosableFileFilter(filtroTxt);
        chooser.setFileFilter(filtroPdf);

        // Actualizar automáticamente la extensión del archivo sugerido al cambiar el selector de formato
        chooser.addPropertyChangeListener(JFileChooser.FILE_FILTER_CHANGED_PROPERTY, evt -> {
            if (evt.getNewValue() instanceof javax.swing.filechooser.FileNameExtensionFilter filtro) {
                String ext = filtro.getExtensions()[0];
                java.io.File actual = chooser.getSelectedFile();
                String nombre = actual != null ? actual.getName() : nombreBase;
                int punto = nombre.lastIndexOf('.');
                if (punto > 0) {
                    nombre = nombre.substring(0, punto);
                }
                java.io.File dir = chooser.getCurrentDirectory();
                chooser.setSelectedFile(new java.io.File(dir, nombre + "." + ext));
            }
        });

        EstilizadorDialogos.estilizarRecursivo(chooser);

        int resultado = chooser.showSaveDialog(this);
        if (resultado != JFileChooser.APPROVE_OPTION) return;

        java.io.File archivo = chooser.getSelectedFile();
        String extSeleccionada = "pdf";
        if (chooser.getFileFilter() instanceof javax.swing.filechooser.FileNameExtensionFilter filtroActivo) {
            extSeleccionada = filtroActivo.getExtensions()[0].toLowerCase();
        }

        String nombreLower = archivo.getName().toLowerCase();
        if (!nombreLower.endsWith(".pdf") && !nombreLower.endsWith(".html")
                && !nombreLower.endsWith(".csv") && !nombreLower.endsWith(".txt")) {
            archivo = new java.io.File(archivo.getAbsolutePath() + "." + extSeleccionada);
            nombreLower = archivo.getName().toLowerCase();
        }

        Map<String, String> resumenActual = dao.obtenerResumenGeneral();

        try {
            if (nombreLower.endsWith(".pdf")) {
                dao.exportarPdfReporte(archivo, resumenActual, filasActuales);
            } else if (nombreLower.endsWith(".html")) {
                java.nio.file.Files.writeString(
                        archivo.toPath(),
                        dao.generarHtmlReporte(resumenActual, filasActuales),
                        java.nio.charset.StandardCharsets.UTF_8
                );
            } else if (nombreLower.endsWith(".csv")) {
                java.nio.file.Files.writeString(
                        archivo.toPath(),
                        dao.generarCsvReporte(resumenActual, filasActuales),
                        java.nio.charset.StandardCharsets.UTF_8
                );
            } else {
                java.nio.file.Files.writeString(
                        archivo.toPath(),
                        dao.generarTextoReporte(resumenActual, filasActuales),
                        java.nio.charset.StandardCharsets.UTF_8
                );
            }

            JOptionPane.showMessageDialog(this,
                    "Reporte exportado correctamente en:\n" + archivo.getAbsolutePath(),
                    "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el archivo:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private JButton crearBoton(String texto, Color fondo, Color textoColor) {
        return new BotonEstilizado(texto, fondo, textoColor);
    }

    // Renderer: pinta en rojo los pendientes > 0
    private static class PendientesRenderer extends javax.swing.table.DefaultTableCellRenderer {
        private final Color COLOR_CARD = new Color(20, 28, 38);

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            int val = v instanceof Integer ? (int) v : 0;
            setForeground(val > 0 ? new Color(239, 68, 68) : new Color(34, 197, 94));
            setBackground(sel ? new Color(212, 175, 55, 60) : COLOR_CARD);
            setHorizontalAlignment(CENTER);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setOpaque(true);
            return this;
        }
    }

}
