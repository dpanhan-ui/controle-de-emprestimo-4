package dpanhan.desktop.ui;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class LoanEditorPanelTest {
    @Test
    void editorUsesLegacySizedFontsAndComfortableControlHeights() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoanEditorPanel editor = new LoanEditorPanel();
            JTextField date = (JTextField) find(editor, "loanDate");
            JLabel equipmentLabel = findLabel(editor, "Aparelho:");
            JButton copyButton = findButton(editor, "Copiar dados do Beneficiário");

            assertEquals(16, date.getFont().getSize());
            assertEquals(16, equipmentLabel.getFont().getSize());
            assertEquals(16, copyButton.getFont().getSize());
            assertTrue(copyButton.getFont().isBold());
            assertTrue(date.getPreferredSize().height >= 32);
            assertTrue(copyButton.getPreferredSize().height >= 33);
        });
    }

    @Test
    void changingAnyEditableLoanFieldMarksTheEditorAsChanged() throws Exception {
        List<String> editableFields = List.of(
                "equipment", "city", "loanDate", "address", "beneficiaryName",
                "responsibleDocument", "beneficiaryPhone", "responsibleName", "responsiblePhone");

        SwingUtilities.invokeAndWait(() -> {
            for (String field : editableFields) {
                LoanEditorPanel editor = new LoanEditorPanel();
                setField(editor, field, "valor de teste");
                assertTrue(editor.isDirty(), field + " changes must enable saving");
            }
        });
    }

    @Test
    void anInvalidLoanDateIsRejectedBeforeSaving() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoanEditorPanel editor = new LoanEditorPanel();
            setField(editor, "loanDate", "31/02/2026");
            assertThrows(DateTimeParseException.class, () -> editor.toLoan(0));
        });
    }

    @Test
    void copyingBeneficiaryDetailsFillsOnlyTheResponsibleNameAndPhone() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoanEditorPanel editor = new LoanEditorPanel();
            setField(editor, "beneficiaryName", "Beneficiário de teste");
            setField(editor, "beneficiaryPhone", "Telefone de teste");
            setField(editor, "loanDate", "15/03/2026");
            findButton(editor, "Copiar dados do Beneficiário").doClick();

            var loan = editor.toLoan(0);
            assertEquals("Beneficiário de teste", loan.beneficiaryName());
            assertEquals("Beneficiário de teste", loan.responsibleName());
            assertEquals("Telefone de teste", loan.responsiblePhone());
        });
    }

    private static void setField(Container parent, String fieldName, String value) {
        Component field = find(parent, fieldName);
        if (field instanceof JTextField textField) {
            textField.setText(value);
        } else if (field instanceof JComboBox<?> comboBox) {
            comboBox.getEditor().setItem(value);
        } else {
            throw new AssertionError("Editable field not found: " + fieldName);
        }
    }

    private static Component find(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container container) {
                try {
                    return find(container, name);
                } catch (IllegalArgumentException ignored) {
                    // Search the next branch of the Swing component tree.
                }
            }
        }
        throw new IllegalArgumentException("No Swing component named " + name);
    }

    private static JButton findButton(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton button && text.equals(button.getText())) {
                return button;
            }
            if (child instanceof Container container) {
                try {
                    return findButton(container, text);
                } catch (IllegalArgumentException ignored) {
                    // Search the next branch of the Swing component tree.
                }
            }
        }
        throw new IllegalArgumentException("No Swing button with the expected label");
    }

    private static JLabel findLabel(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JLabel label && text.equals(label.getText())) {
                return label;
            }
            if (child instanceof Container container) {
                try {
                    return findLabel(container, text);
                } catch (IllegalArgumentException ignored) {
                    // Search the next branch of the Swing component tree.
                }
            }
        }
        throw new IllegalArgumentException("No Swing label with the expected text");
    }
}
