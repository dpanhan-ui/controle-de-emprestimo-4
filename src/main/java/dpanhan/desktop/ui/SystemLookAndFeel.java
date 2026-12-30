package dpanhan.desktop.ui;

import javax.swing.UIManager;

public final class SystemLookAndFeel {
    private SystemLookAndFeel() {}

    public static void install() throws Exception {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        }
    }
}
