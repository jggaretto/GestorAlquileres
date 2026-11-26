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

public class PropiedadesPanel extends PanelFondoImagen {

    // Tema Dark Luxury
    private final Color COLOR_FONDO = new Color(11, 18, 25);
    private final Color COLOR_CARD = new Color(20, 28, 38);

    private final Color COLOR_ACCENTO_ORO = new Color(212, 175, 55);

    private final Color COLOR_SIDEBAR = new Color(20, 25, 30);

    private final Color COLOR_BORDE = new Color(45, 55, 65);

    private final Color COLOR_TEXTO_SECUNDARIO = new Color(170, 180, 190);

    private JTextField txtDireccion;
    private JTextField txtTipo;
    private JTextField txtPrecioMensual;
    private JTextField txtIdPropietario;
    private JTextField txtBuscar;
    private JComboBox<String> cmbDisponible;

    private JButton btnGuardar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnBuscar;

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    

    public PropiedadesPanel() {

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

        JLabel lblTitulo = new JLabel("Propiedades");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo =
                new JLabel("Administración de propiedades registradas");

        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(COLOR_TEXTO_SECUNDARIO);

        panelTitulos.add(lblTitulo);
        panelTitulos.add(Box.createVerticalStrut(3));
        panelTitulos.add(lblSubtitulo);

        header.add(panelTitulos, BorderLayout.WEST);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        busqueda.setOpaque(false);

        txtBuscar = crearInputElegante(18);
        btnBuscar = crearBoton("BUSCAR", COLOR_SIDEBAR, Color.WHITE);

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

        txtDireccion = crearInputElegante(1);
        txtTipo = crearInputElegante(1);
        txtPrecioMensual = crearInputElegante(1);
        txtIdPropietario = crearInputElegante(1);
        cmbDisponible = crearComboDisponibilidad();

        formulario.add(crearCampo("DIRECCIÓN", txtDireccion));
        formulario.add(crearCampo("TIPO DE PROPIEDAD", txtTipo));
        formulario.add(crearCampo("PRECIO MENSUAL", txtPrecioMensual));
        formulario.add(crearCampo("ID DEL PROPIETARIO", txtIdPropietario));
        formulario.add(crearCampo("DISPONIBILIDAD", cmbDisponible));

        cuerpo.add(formulario, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new String[]{
                        "ID",
                        "Dirección",
                        "Tipo",
                        "Precio",
                        "Disponible",
                        "ID Propietario"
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

    private JComboBox<String> crearComboDisponibilidad() {
        JComboBox<String> combo = new JComboBox<>(new String[]{"Disponible", "No disponible"});
        combo.setBackground(new Color(30, 40, 52));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        combo.setFocusable(false);
        combo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_BORDE),
                        new EmptyBorder(5, 12, 5, 12)
                )
        );
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                );
                label.setBackground(isSelected ? COLOR_ACCENTO_ORO : new Color(30, 40, 52));
                label.setForeground(isSelected ? Color.BLACK : Color.WHITE);
                label.setBorder(new EmptyBorder(8, 14, 8, 14));
                return label;
            }
        });
        return combo;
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

    public JTextField getTxtDireccion() {
        return txtDireccion;
    }

    public JTextField getTxtTipo() {
        return txtTipo;
    }

    public JTextField getTxtPrecioMensual() {
        return txtPrecioMensual;
    }

    public JTextField getTxtIdPropietario() {
        return txtIdPropietario;
    }

    public JTextField getTxtBuscar() {
        return txtBuscar;
    }

    public JComboBox<String> getCmbDisponible() {
        return cmbDisponible;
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
