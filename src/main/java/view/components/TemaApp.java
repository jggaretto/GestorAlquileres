package view.components;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import java.awt.Color;
import java.awt.Font;

public final class TemaApp {

    public static final Color FONDO = new Color(11, 18, 25);
    public static final Color CARD = new Color(20, 28, 38);
    public static final Color SIDEBAR = new Color(20, 25, 30);
    public static final Color HOVER = new Color(35, 45, 55);
    public static final Color ACENTO = new Color(212, 175, 55);
    public static final Color BORDE = new Color(45, 55, 65);
    public static final Color TEXTO_SECUNDARIO = new Color(170, 180, 190);

    private TemaApp() {}

    /**
     * Configura el Look & Feel global y registra el estilo Dark Luxury para todos los
     * JOptionPane, JFileChooser y tooltips de la aplicación.
     */
    public static void aplicarTemaGlobal() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Registrar UI personalizada para todos los JOptionPane (showMessageDialog / showConfirmDialog)
        UIManager.put("OptionPaneUI", TemaOptionPaneUI.class.getName());
        UIManager.getDefaults().put(TemaOptionPaneUI.class.getName(), TemaOptionPaneUI.class);

        UIManager.put("OptionPane.background", new ColorUIResource(CARD));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("SansSerif", Font.BOLD, 12));
        UIManager.put("OptionPane.okButtonText", "ACEPTAR");
        UIManager.put("OptionPane.yesButtonText", "SÍ, CONFIRMAR");
        UIManager.put("OptionPane.noButtonText", "NO");
        UIManager.put("OptionPane.cancelButtonText", "CANCELAR");

        // Textos en español y colores base para JFileChooser
        UIManager.put("FileChooser.lookInLabelText", "Buscar en:");
        UIManager.put("FileChooser.saveInLabelText", "Guardar en:");
        UIManager.put("FileChooser.fileNameLabelText", "Nombre del archivo:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Tipo de archivo:");
        UIManager.put("FileChooser.saveButtonText", "GUARDAR");
        UIManager.put("FileChooser.openButtonText", "ABRIR");
        UIManager.put("FileChooser.cancelButtonText", "CANCELAR");
        UIManager.put("FileChooser.upFolderToolTipText", "Subir un nivel");
        UIManager.put("FileChooser.homeFolderToolTipText", "Carpeta personal");
        UIManager.put("FileChooser.newFolderToolTipText", "Crear nueva carpeta");
        UIManager.put("FileChooser.listViewButtonToolTipText", "Vista de lista");
        UIManager.put("FileChooser.detailsViewButtonToolTipText", "Vista de detalles");

        // Tooltips oscuros con borde dorado
        UIManager.put("ToolTip.background", new ColorUIResource(SIDEBAR));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.font", new Font("SansSerif", Font.PLAIN, 12));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACENTO, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }
}
