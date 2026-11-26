package view.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

/**
 * Aplica el estilo Dark Luxury a ventanas de selección de archivos (JFileChooser)
 * para mantener coherencia visual al exportar reportes.
 */
public final class EstilizadorDialogos {

    private static final Color COLOR_INPUT = new Color(30, 40, 52);
    private static final Color COLOR_BTN_SEC = new Color(35, 45, 58);
    private static final Color COLOR_BTN_SEC_HOVER = new Color(50, 62, 78);
    private static final Color COLOR_ORO_HOVER = new Color(232, 197, 82);

    private EstilizadorDialogos() {}

    public static JFileChooser crearFileChooserEstilizado(String titulo, java.io.File archivoSugerido) {
        JFileChooser chooser = new JFileChooser() {
            @Override
            protected JDialog createDialog(Component parent) throws HeadlessException {
                JDialog dialog = super.createDialog(parent);
                dialog.getContentPane().setBackground(TemaApp.FONDO);
                if (dialog.getContentPane() instanceof JComponent jc) {
                    jc.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(3, 0, 0, 0, TemaApp.ACENTO),
                            new EmptyBorder(12, 16, 12, 16)
                    ));
                }
                estilizarRecursivo(dialog.getContentPane());
                dialog.setSize(new Dimension(680, 460));
                dialog.setLocationRelativeTo(parent);
                return dialog;
            }
        };

        chooser.setDialogTitle(titulo);
        chooser.setApproveButtonText("GUARDAR");
        if (archivoSugerido != null) {
            chooser.setSelectedFile(archivoSugerido);
        }
        estilizarRecursivo(chooser);
        return chooser;
    }

    public static void estilizarRecursivo(Component comp) {
        if (comp == null) return;

        if (comp instanceof JPanel || comp instanceof JFileChooser || comp instanceof JToolBar) {
            comp.setBackground(TemaApp.FONDO);
            comp.setForeground(Color.WHITE);
            if (comp instanceof JToolBar tb) {
                tb.setBorderPainted(false);
                tb.setFloatable(false);
            }
        } else if (comp instanceof JLabel lbl) {
            lbl.setForeground(TemaApp.TEXTO_SECUNDARIO);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        } else if (comp instanceof JTextField txt) {
            txt.setBackground(COLOR_INPUT);
            txt.setForeground(Color.WHITE);
            txt.setCaretColor(TemaApp.ACENTO);
            txt.setFont(new Font("SansSerif", Font.PLAIN, 13));
            txt.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TemaApp.BORDE),
                    new EmptyBorder(6, 10, 6, 10)
            ));
        } else if (comp instanceof JComboBox<?> cmb) {
            cmb.setBackground(COLOR_INPUT);
            cmb.setForeground(Color.WHITE);
            cmb.setFont(new Font("SansSerif", Font.PLAIN, 13));
            cmb.setBorder(BorderFactory.createLineBorder(TemaApp.BORDE));
        } else if (comp instanceof JList<?> list) {
            list.setBackground(TemaApp.CARD);
            list.setForeground(Color.WHITE);
            list.setSelectionBackground(new Color(212, 175, 55, 80));
            list.setSelectionForeground(Color.WHITE);
            list.setFont(new Font("SansSerif", Font.PLAIN, 13));
        } else if (comp instanceof JTable table) {
            EstilizadorTabla.apply(table);
        } else if (comp instanceof JScrollPane sp) {
            sp.setBackground(TemaApp.CARD);
            sp.getViewport().setBackground(TemaApp.CARD);
            sp.setBorder(BorderFactory.createLineBorder(TemaApp.BORDE));
        } else if (comp instanceof AbstractButton btn) {
            estilizarBotonChooser(btn);
        }

        if (comp instanceof Container cont) {
            for (Component hijo : cont.getComponents()) {
                estilizarRecursivo(hijo);
            }
        }
    }

    private static void estilizarBotonChooser(AbstractButton btn) {
        String texto = btn.getText() != null ? btn.getText().trim() : "";
        if (texto.isEmpty()) {
            // Botones de ícono en la barra superior del JFileChooser
            btn.setBackground(COLOR_BTN_SEC);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TemaApp.BORDE),
                    new EmptyBorder(5, 8, 5, 8)
            ));
            return;
        }

        if (texto.equalsIgnoreCase("Cancel") || texto.equalsIgnoreCase("Cancelar")) {
            btn.setText("CANCELAR");
        } else if (texto.equalsIgnoreCase("Save") || texto.equalsIgnoreCase("Open") || texto.equalsIgnoreCase("Guardar")) {
            btn.setText("GUARDAR");
        }

        boolean esPrimario = btn.getText().toLowerCase(Locale.ROOT).contains("guardar");
        Color fondoBase = esPrimario ? TemaApp.ACENTO : COLOR_BTN_SEC;
        Color fondoHover = esPrimario ? COLOR_ORO_HOVER : COLOR_BTN_SEC_HOVER;
        Color colorTexto = esPrimario ? Color.BLACK : Color.WHITE;

        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(fondoBase);
        btn.setForeground(colorTexto);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(esPrimario ? TemaApp.ACENTO : TemaApp.BORDE),
                new EmptyBorder(8, 20, 8, 20)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(fondoHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(fondoBase);
            }
        });
    }
}
