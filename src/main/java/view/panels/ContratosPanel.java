package view.panels;

import view.components.ScrollPaneModerno;
import view.components.CampoFormulario;
import view.components.BotonEstilizado;
import view.components.CampoTextoEstilizado;
import view.components.EstilizadorTabla;
import view.components.PanelFondoImagen;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class ContratosPanel extends PanelFondoImagen {

    // Tema Dark Luxury
    private final Color COLOR_FONDO = new Color(11, 18, 25);
    private final Color COLOR_CARD = new Color(20, 28, 38);

    private final Color COLOR_ACCENTO_ORO = new Color(212, 175, 55);

    private final Color COLOR_SIDEBAR = new Color(20, 25, 30);

    private final Color COLOR_BORDE = new Color(45, 55, 65);

    private final Color COLOR_TEXTO_SECUNDARIO = new Color(170, 180, 190);

    private JTextField txtFechaInicio;
    private JTextField txtFechaFin;
    private JTextField txtMonto;
    private JTextField txtIdInquilino;
    private JTextField txtIdPropiedad;
    private JTextField txtBuscar;

    private JButton btnGuardar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnBuscar;

    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public ContratosPanel() {

        super(new BorderLayout(0, 14), new Color(5, 10, 18, 215));

        setBackground(COLOR_FONDO);

        setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(3, 0, 0, 0, COLOR_ACCENTO_ORO),
                        new EmptyBorder(16, 24, 16, 24)
                )
        );

        add(crearHeader(), BorderLayout.NORTH);
        add(crearContenedorCuerpo(), BorderLayout.CENTER);
        add(crearPanelBotones(), BorderLayout.SOUTH);
    }

    private JPanel crearHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel panelTitulos = new JPanel();
        panelTitulos.setOpaque(false);
        panelTitulos.setLayout(new BoxLayout(panelTitulos, BoxLayout.Y_AXIS));

        JLabel lblTitulo = new JLabel("Contratos");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo =
                new JLabel("Administración de contratos registrados");

        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(COLOR_TEXTO_SECUNDARIO);

        panelTitulos.add(lblTitulo);
        panelTitulos.add(Box.createVerticalStrut(3));
        panelTitulos.add(lblSubtitulo);

        header.add(panelTitulos, BorderLayout.WEST);

        JPanel busqueda =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        busqueda.setOpaque(false);

        txtBuscar = crearInputElegante(18);

        btnBuscar =
                crearBoton(
                        "BUSCAR",
                        COLOR_SIDEBAR,
                        Color.WHITE
                );

        busqueda.add(txtBuscar);
        busqueda.add(btnBuscar);

        header.add(busqueda, BorderLayout.EAST);

        return header;
    }

    private JPanel crearContenedorCuerpo() {

        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);

        JPanel formulario = new JPanel(new GridLayout(0, 3, 16, 10));
        formulario.setBackground(COLOR_CARD);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                new EmptyBorder(14, 18, 14, 18)
        ));

        txtFechaInicio = crearInputElegante(1);
        txtFechaFin = crearInputElegante(1);
        txtMonto = crearInputElegante(1);
        txtIdInquilino = crearInputElegante(1);
        txtIdPropiedad = crearInputElegante(1);

        formulario.add(crearCampo("FECHA INICIO (AAAA-MM-DD)", txtFechaInicio));
        formulario.add(crearCampo("FECHA FIN (AAAA-MM-DD)", txtFechaFin));
        formulario.add(crearCampo("MONTO", txtMonto));
        formulario.add(crearCampo("ID INQUILINO", txtIdInquilino));
        formulario.add(crearCampo("ID PROPIEDAD", txtIdPropiedad));

        cuerpo.add(formulario, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{
                        "ID",
                        "Fecha Inicio",
                        "Fecha Fin",
                        "Monto",
                        "ID Inquilino",
                        "ID Propiedad"
                },
                0
        );

        tabla = new JTable(modeloTabla);
        estilizarTabla(tabla);

        JScrollPane scroll = new ScrollPaneModerno(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        scroll.getViewport().setBackground(COLOR_CARD);

        cuerpo.add(scroll, BorderLayout.CENTER);

        return cuerpo;
    }

    private JPanel crearPanelBotones() {

        JPanel panel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                0
                        )
                );

        panel.setOpaque(false);

        btnLimpiar =
                crearBoton(
                        "LIMPIAR",
                        new Color(90, 100, 115),
                        Color.WHITE
                );

        btnEliminar =
                crearBoton(
                        "ELIMINAR",
                        new Color(153, 27, 27),
                        Color.WHITE
                );

        btnModificar =
                crearBoton(
                        "MODIFICAR",
                        COLOR_SIDEBAR,
                        Color.WHITE
                );

        btnGuardar =
                crearBoton(
                        "GUARDAR",
                        COLOR_ACCENTO_ORO,
                        Color.BLACK
                );

        panel.add(btnLimpiar);
        panel.add(btnEliminar);
        panel.add(btnModificar);
        panel.add(btnGuardar);

        return panel;
    }

    private JPanel crearCampo(
            String titulo,
            JComponent campo
    ) {
        return new CampoFormulario(titulo, campo);
    }

    private JTextField crearInputElegante(int cols) {
        return new CampoTextoEstilizado(cols);
    }

    private JButton crearBoton(
            String texto,
            Color fondo,
            Color textoColor
    ) {
        return new BotonEstilizado(texto, fondo, textoColor);
    }

    private void estilizarTabla(JTable tabla) {
        EstilizadorTabla.apply(tabla);
    }

    // GETTERS

    public JTextField getTxtFechaInicio() {
        return txtFechaInicio;
    }

    public JTextField getTxtFechaFin() {
        return txtFechaFin;
    }

    public JTextField getTxtMonto() {
        return txtMonto;
    }

    public JTextField getTxtIdInquilino() {
        return txtIdInquilino;
    }

    public JTextField getTxtIdPropiedad() {
        return txtIdPropiedad;
    }

    public JTextField getTxtBuscar() {
        return txtBuscar;
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }

    public JButton getBtnModificar() {
        return btnModificar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JButton getBtnBuscar() {
        return btnBuscar;
    }

    public JTable getTabla() {
        return tabla;
    }

}
