package view.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicOptionPaneUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

/**
 * UI personalizada para JOptionPane con estética Dark Luxury (fondo oscuro,
 * barra superior dorada, íconos vectoriales según tipo de mensaje y botones estilizados).
 */
public class TemaOptionPaneUI extends BasicOptionPaneUI {

    private static final Color COLOR_EXITO = new Color(34, 197, 94);
    private static final Color COLOR_ADVERTENCIA = new Color(245, 158, 11);
    private static final Color COLOR_ERROR = new Color(239, 68, 68);
    private static final Color COLOR_BTN_SEC = new Color(35, 45, 58);
    private static final Color COLOR_BTN_SEC_HOVER = new Color(50, 62, 78);
    private static final Color COLOR_ORO_HOVER = new Color(232, 197, 82);

    public static ComponentUI createUI(JComponent x) {
        return new TemaOptionPaneUI();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        optionPane.setBackground(TemaApp.CARD);
        optionPane.setForeground(Color.WHITE);
        optionPane.setOpaque(true);
        optionPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaApp.BORDE, 1),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(3, 0, 0, 0, TemaApp.ACENTO),
                        new EmptyBorder(20, 26, 18, 26)
                )
        ));
    }

    @Override
    protected Container createMessageArea() {
        Container area = super.createMessageArea();
        estilizarArbolComponentes(area);
        return area;
    }

    @Override
    protected Container createButtonArea() {
        Container area = super.createButtonArea();
        if (area instanceof JComponent jc) {
            jc.setOpaque(false);
            jc.setBorder(new EmptyBorder(18, 0, 2, 0));
        }
        return area;
    }

    @Override
    protected void addButtonComponents(Container container, Object[] buttons, int initialIndex) {
        super.addButtonComponents(container, buttons, initialIndex);
        container.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        Component[] comps = container.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] instanceof JButton btn) {
                traducirYEstilizarBoton(btn, i == 0 || esBotonPrimario(btn.getText()));
            }
        }
    }

    @Override
    protected Icon getIconForType(int messageType) {
        int tipoEfectivo = deducirTipoPorMensaje(messageType);
        return switch (tipoEfectivo) {
            case JOptionPane.ERROR_MESSAGE -> new IconoCircular("✕", COLOR_ERROR, Color.WHITE);
            case JOptionPane.WARNING_MESSAGE -> new IconoCircular("!", COLOR_ADVERTENCIA, Color.BLACK);
            case JOptionPane.QUESTION_MESSAGE -> new IconoCircular("?", TemaApp.ACENTO, Color.BLACK);
            default -> new IconoCircular("✓", COLOR_EXITO, Color.WHITE);
        };
    }

    private int deducirTipoPorMensaje(int messageType) {
        if (messageType == JOptionPane.ERROR_MESSAGE
                || messageType == JOptionPane.WARNING_MESSAGE
                || messageType == JOptionPane.QUESTION_MESSAGE) {
            return messageType;
        }
        Object msgObj = optionPane != null ? optionPane.getMessage() : null;
        String texto = msgObj != null ? msgObj.toString().toLowerCase(Locale.ROOT) : "";

        if (texto.contains("error") || texto.contains("no se pudo")
                || texto.contains("incorrect") || texto.contains("deben ser")
                || texto.contains("formato")) {
            return JOptionPane.ERROR_MESSAGE;
        }
        if (texto.contains("completa") || texto.contains("completá")
                || texto.contains("selecciona") || texto.contains("seleccioná")
                || texto.contains("duplicado") || texto.contains("no hay")) {
            return JOptionPane.WARNING_MESSAGE;
        }
        if (texto.contains("¿") || texto.contains("seguro") || texto.contains("confirmar")) {
            return JOptionPane.QUESTION_MESSAGE;
        }
        return JOptionPane.INFORMATION_MESSAGE;
    }

    private boolean esBotonPrimario(String texto) {
        if (texto == null) return false;
        String t = texto.trim().toLowerCase(Locale.ROOT);
        return t.equals("ok") || t.equals("aceptar") || t.equals("yes") || t.equals("sí") || t.equals("si");
    }

    private void traducirYEstilizarBoton(JButton btn, boolean primario) {
        String txt = btn.getText() != null ? btn.getText().trim() : "";
        if (txt.equalsIgnoreCase("OK")) {
            btn.setText("ACEPTAR");
        } else if (txt.equalsIgnoreCase("Yes") || txt.equalsIgnoreCase("Sí") || txt.equalsIgnoreCase("Si")) {
            btn.setText("SÍ, CONFIRMAR");
        } else if (txt.equalsIgnoreCase("No")) {
            btn.setText("NO");
        } else if (txt.equalsIgnoreCase("Cancel") || txt.equalsIgnoreCase("Cancelar")) {
            btn.setText("CANCELAR");
        } else {
            btn.setText(txt.toUpperCase(Locale.ROOT));
        }

        Color fondoBase = primario ? TemaApp.ACENTO : COLOR_BTN_SEC;
        Color fondoHover = primario ? COLOR_ORO_HOVER : COLOR_BTN_SEC_HOVER;
        Color colorTexto = primario ? Color.BLACK : Color.WHITE;

        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(fondoBase);
        btn.setForeground(colorTexto);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primario ? TemaApp.ACENTO : TemaApp.BORDE, 1),
                new EmptyBorder(9, 22, 9, 22)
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

    private void estilizarArbolComponentes(Component comp) {
        if (comp instanceof JPanel panel) {
            panel.setOpaque(false);
            panel.setBackground(TemaApp.CARD);
        } else if (comp instanceof JLabel lbl) {
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
            if (lbl.getIcon() == null && lbl.getText() != null && !lbl.getText().isEmpty()) {
                lbl.setBorder(new EmptyBorder(2, 6, 2, 4));
            }
        }
        if (comp instanceof Container cont) {
            for (Component hijo : cont.getComponents()) {
                estilizarArbolComponentes(hijo);
            }
        }
    }

    private static class IconoCircular implements Icon {
        private final String simbolo;
        private final Color colorFondo;
        private final Color colorSimbolo;

        IconoCircular(String simbolo, Color colorFondo, Color colorSimbolo) {
            this.simbolo = simbolo;
            this.colorFondo = colorFondo;
            this.colorSimbolo = colorSimbolo;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int size = getIconWidth();
            // Halo exterior suave
            g2.setColor(new Color(colorFondo.getRed(), colorFondo.getGreen(), colorFondo.getBlue(), 45));
            g2.fillOval(x, y, size, size);

            // Círculo principal
            int pad = 5;
            g2.setColor(colorFondo);
            g2.fillOval(x + pad, y + pad, size - pad * 2, size - pad * 2);

            // Símbolo centrado
            g2.setColor(colorSimbolo);
            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (size - fm.stringWidth(simbolo)) / 2;
            int ty = y + (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(simbolo, tx, ty);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 44;
        }

        @Override
        public int getIconHeight() {
            return 44;
        }
    }
}
