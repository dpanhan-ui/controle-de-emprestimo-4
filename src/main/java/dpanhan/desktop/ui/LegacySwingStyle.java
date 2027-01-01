package dpanhan.desktop.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

final class LegacySwingStyle {
    private static final int FONT_SIZE = 16;
    private static final int CONTROL_HEIGHT = 33;

    private LegacySwingStyle() {}

    static void applyTo(Component component) {
        int style = component instanceof JButton || component instanceof JTableHeader
                ? Font.BOLD
                : Font.PLAIN;
        String family = component instanceof javax.swing.JTextArea ? Font.MONOSPACED : Font.SANS_SERIF;
        component.setFont(new Font(family, style, FONT_SIZE));

        if (component instanceof JButton button) {
            button.setMargin(new Insets(5, 12, 5, 12));
        }
        if (component instanceof JTextComponent textComponent) {
            ensurePreferredHeight(textComponent);
        }
        if (component instanceof JComboBox<?> comboBox) {
            ensurePreferredHeight(comboBox);
        }
        if (component instanceof JList<?> list) {
            list.setFixedCellHeight(Math.max(list.getFixedCellHeight(), 28));
        }
        if (component instanceof JTable table) {
            table.setRowHeight(Math.max(table.getRowHeight(), 30));
        }

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyTo(child);
            }
        }
    }

    static void packAndCenter(
            Window window, Window owner, Dimension legacySize, Dimension minimumSize) {
        applyTo(window);
        window.pack();

        GraphicsConfiguration configuration = owner != null
                ? owner.getGraphicsConfiguration()
                : window.getGraphicsConfiguration();
        if (configuration == null) {
            configuration = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();
        }
        Rectangle bounds = configuration.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(configuration);
        Dimension available = new Dimension(
                bounds.width - insets.left - insets.right,
                bounds.height - insets.top - insets.bottom);
        Dimension preferred = new Dimension(
                Math.max(window.getWidth(), legacySize.width),
                Math.max(window.getHeight(), legacySize.height));
        Dimension fitted = fitWithin(preferred, minimumSize, available);
        window.setMinimumSize(new Dimension(
                Math.min(minimumSize.width, fitted.width),
                Math.min(minimumSize.height, fitted.height)));
        window.setSize(fitted);
        window.setLocationRelativeTo(owner);
    }

    static Dimension fitWithin(Dimension preferred, Dimension minimum, Dimension available) {
        int width = Math.max(1, Math.min(preferred.width, available.width));
        int height = Math.max(1, Math.min(preferred.height, available.height));
        return new Dimension(
                Math.max(width, Math.min(available.width, Math.max(1, minimum.width))),
                Math.max(height, Math.min(available.height, Math.max(1, minimum.height))));
    }

    private static void ensurePreferredHeight(JComponent component) {
        Dimension preferred = component.getPreferredSize();
        if (preferred.height < CONTROL_HEIGHT) {
            component.setPreferredSize(new Dimension(preferred.width, CONTROL_HEIGHT));
        }
    }
}
