package dpanhan.desktop.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.swing.UIManager;
import org.junit.jupiter.api.Test;

class SystemLookAndFeelTest {
    @Test
    void applicationUsesTheOperatingSystemsLookAndFeel() throws Exception {
        SystemLookAndFeel.install();

        assertEquals(UIManager.getSystemLookAndFeelClassName(), UIManager.getLookAndFeel().getClass().getName());
    }
}
