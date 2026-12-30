package dpanhan.desktop;

import dpanhan.desktop.config.MdbPathSettings;
import dpanhan.desktop.persistence.MdbDatabaseValidator;
import dpanhan.desktop.ui.MainWindow;
import dpanhan.desktop.ui.SystemLookAndFeel;
import javax.swing.SwingUtilities;

public final class DesktopApplication {
    private DesktopApplication() {}

    public static void main(String[] args) throws Exception {
        SystemLookAndFeel.install();
        SwingUtilities.invokeLater(() ->
                new MainWindow(new MdbPathSettings(), new MdbDatabaseValidator()).start());
    }
}
