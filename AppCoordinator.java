import javax.swing.*;
import java.awt.*;

public class AppCoordinator {

    private static BackendEngine.SystemBootstrap backend;
    private static CyberDashboardViewer viewer;

    public static void main(String[] args) {
        configureSystemProperties();
        backend = new BackendEngine.SystemBootstrap();
        wireDetectorCallback();
        viewer = new CyberDashboardViewer(backend);
        viewer.launch();
        backend.getSecurityLog().writeLog("INFO", "AppCoordinator launched CTTMS desktop UI");
    }

    private static void configureSystemProperties() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("sun.java2d.opengl", "false");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        UIManager.put("OptionPane.background", new Color(16, 20, 30));
        UIManager.put("Panel.background", new Color(16, 20, 30));
        UIManager.put("OptionPane.messageForeground", new Color(210, 225, 245));
        UIManager.put("Button.background", new Color(22, 28, 42));
        UIManager.put("Button.foreground", new Color(0, 255, 128));
        UIManager.put("TextField.background", new Color(16, 22, 36));
        UIManager.put("TextField.foreground", new Color(0, 255, 128));
        UIManager.put("TextField.caretForeground", new Color(0, 255, 128));
        UIManager.put("ComboBox.background", new Color(22, 28, 42));
        UIManager.put("ComboBox.foreground", new Color(0, 180, 255));
        UIManager.put("ScrollBar.thumb", new Color(0, 180, 255));
        UIManager.put("ScrollBar.track", new Color(22, 28, 42));
        UIManager.put("Table.background", new Color(16, 20, 30));
        UIManager.put("Table.foreground", new Color(210, 225, 245));
        UIManager.put("Table.gridColor", new Color(30, 40, 60));
        UIManager.put("TableHeader.background", new Color(22, 28, 42));
        UIManager.put("TableHeader.foreground", new Color(0, 180, 255));
        UIManager.put("Label.foreground", new Color(210, 225, 245));
        UIManager.put("ToolTip.background", new Color(22, 28, 42));
        UIManager.put("ToolTip.foreground", new Color(0, 255, 128));
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(new Color(0, 180, 255), 1));
    }

    private static void wireDetectorCallback() {
        backend.getSimulationController().getDetector().setAlertCallback(alertMessage -> {
            SwingUtilities.invokeLater(() -> {
                backend.getSecurityLog().writeLog("CRITICAL", alertMessage);
            });
        });
    }
}
