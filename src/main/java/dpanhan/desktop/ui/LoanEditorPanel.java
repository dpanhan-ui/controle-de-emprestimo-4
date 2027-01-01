package dpanhan.desktop.ui;

import dpanhan.desktop.loan.Loan;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

final class LoanEditorPanel extends JPanel {
    private static final String DEFAULT_CITY = "Amparo-SP";
    private static final String[] EQUIPMENT_OPTIONS = {
        "cadeira de rodas",
        "par de muletas",
        "colchão d'água",
        "colchão casca de ovo",
        "andador",
        "bengala canadense",
        "cadeira p/ banho",
        "cama hospitalar"
    };
    private static final String[] CITY_OPTIONS = {DEFAULT_CITY, "Mt Alegre Sul -SP"};
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final JComboBox<String> equipment = editableCombo("equipment", EQUIPMENT_OPTIONS);
    private final JComboBox<String> city = editableCombo("city", CITY_OPTIONS);
    private final JTextField loanDate = textField("loanDate");
    private final JTextField beneficiaryName = textField("beneficiaryName");
    private final JTextField address = textField("address");
    private final JTextField beneficiaryPhone = textField("beneficiaryPhone");
    private final JTextField responsibleName = textField("responsibleName");
    private final JTextField responsibleDocument = textField("responsibleDocument");
    private final JTextField responsiblePhone = textField("responsiblePhone");
    private final JButton copyBeneficiary = new JButton("Copiar dados do Beneficiário");
    private final List<Runnable> changeListeners = new ArrayList<>();
    private boolean loading;
    private EditorValues baseline;

    LoanEditorPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel fields = new JPanel(new GridBagLayout());
        int row = 0;
        addField(fields, "Aparelho:", equipment, row++);
        addField(fields, "Data do empréstimo (dd/MM/aaaa):", loanDate, row++);

        JPanel beneficiaryFields = new JPanel(new GridBagLayout());
        beneficiaryFields.setBorder(BorderFactory.createTitledBorder("Beneficiário"));
        int beneficiaryRow = 0;
        addField(beneficiaryFields, "Nome:", beneficiaryName, beneficiaryRow++);
        addField(beneficiaryFields, "Endereço:", address, beneficiaryRow++);
        addField(beneficiaryFields, "Cidade:", city, beneficiaryRow++);
        addField(beneficiaryFields, "Telefone:", beneficiaryPhone, beneficiaryRow++);
        addFullWidth(fields, beneficiaryFields, row++);

        JPanel responsibleFields = new JPanel(new GridBagLayout());
        responsibleFields.setBorder(BorderFactory.createTitledBorder("Responsável"));
        int responsibleRow = 0;
        addField(responsibleFields, "Nome:", responsibleName, responsibleRow++);
        addField(responsibleFields, "RG:", responsibleDocument, responsibleRow++);
        addField(responsibleFields, "Telefone:", responsiblePhone, responsibleRow++);
        copyBeneficiary.addActionListener(event -> copyBeneficiaryDetails());
        addFullWidth(responsibleFields, copyBeneficiary, responsibleRow);
        addFullWidth(fields, responsibleFields, row);

        add(fields, BorderLayout.CENTER);
        installChangeTracking();
        LegacySwingStyle.applyTo(this);
        reset();
    }

    boolean isDirty() {
        return !currentValues().equals(baseline);
    }

    boolean hasInput() {
        return isDirty();
    }

    void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    void setEditable(boolean editable) {
        equipment.setEnabled(editable);
        city.setEnabled(editable);
        loanDate.setEnabled(editable);
        beneficiaryName.setEnabled(editable);
        address.setEnabled(editable);
        beneficiaryPhone.setEnabled(editable);
        responsibleName.setEnabled(editable);
        responsibleDocument.setEnabled(editable);
        responsiblePhone.setEnabled(editable);
        copyBeneficiary.setEnabled(editable);
    }

    Loan toLoan(long id) {
        EditorValues values = currentValues();
        LocalDate parsedDate = LocalDate.parse(values.loanDate().trim(), DATE_FORMAT);
        return new Loan(
                id,
                values.equipment().trim(),
                values.city().trim(),
                parsedDate,
                values.address().trim(),
                values.beneficiaryName().trim(),
                values.responsibleDocument().trim(),
                values.beneficiaryPhone().trim(),
                values.responsibleName().trim(),
                values.responsiblePhone().trim());
    }

    void setLoan(Loan loan) {
        loading = true;
        try {
            equipment.setSelectedItem(loan.equipment());
            city.setSelectedItem(loan.city());
            loanDate.setText(formatDate(loan.loanDate()));
            address.setText(loan.address());
            beneficiaryName.setText(loan.beneficiaryName());
            responsibleDocument.setText(loan.responsibleDocument());
            beneficiaryPhone.setText(loan.beneficiaryPhone());
            responsibleName.setText(loan.responsibleName());
            responsiblePhone.setText(loan.responsiblePhone());
            baseline = currentValues();
        } finally {
            loading = false;
        }
        notifyChangeListeners();
    }

    void reset() {
        loading = true;
        try {
            equipment.setSelectedItem("");
            city.setSelectedItem(DEFAULT_CITY);
            loanDate.setText("");
            address.setText("");
            beneficiaryName.setText("");
            responsibleDocument.setText("");
            beneficiaryPhone.setText("");
            responsibleName.setText("");
            responsiblePhone.setText("");
            baseline = currentValues();
        } finally {
            loading = false;
        }
        notifyChangeListeners();
    }

    private void copyBeneficiaryDetails() {
        responsibleName.setText(beneficiaryName.getText());
        responsiblePhone.setText(beneficiaryPhone.getText());
    }

    private void installChangeTracking() {
        addDocumentListener(loanDate);
        addDocumentListener(beneficiaryName);
        addDocumentListener(address);
        addDocumentListener(beneficiaryPhone);
        addDocumentListener(responsibleName);
        addDocumentListener(responsibleDocument);
        addDocumentListener(responsiblePhone);
        addComboTracking(equipment);
        addComboTracking(city);
    }

    private void addDocumentListener(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                changed();
            }
        });
    }

    private void addComboTracking(JComboBox<String> combo) {
        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        editor.setName(combo.getName() + "Editor");
        addDocumentListener(editor);
        combo.addActionListener(event -> changed());
    }

    private void changed() {
        if (!loading) {
            notifyChangeListeners();
        }
    }

    private void notifyChangeListeners() {
        for (Runnable listener : changeListeners) {
            listener.run();
        }
    }

    private EditorValues currentValues() {
        return new EditorValues(
                comboText(equipment),
                comboText(city),
                loanDate.getText(),
                address.getText(),
                beneficiaryName.getText(),
                responsibleDocument.getText(),
                beneficiaryPhone.getText(),
                responsibleName.getText(),
                responsiblePhone.getText());
    }

    private static String comboText(JComboBox<String> combo) {
        Object value = combo.getEditor().getItem();
        return value == null ? "" : value.toString();
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : DATE_FORMAT.format(date);
    }

    private static JTextField textField(String name) {
        JTextField field = new JTextField(28);
        field.setName(name);
        return field;
    }

    private static JComboBox<String> editableCombo(String name, String[] choices) {
        JComboBox<String> combo = new JComboBox<>(choices);
        combo.setEditable(true);
        combo.setName(name);
        return combo;
    }

    private static void addField(JPanel panel, String label, java.awt.Component field, int row) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_END;
        labelConstraints.insets = new Insets(4, 4, 4, 8);
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 4, 4, 4);
        panel.add(field, fieldConstraints);
    }

    private static void addFullWidth(JPanel panel, java.awt.Component field, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(5, 4, 5, 4);
        panel.add(field, constraints);
    }

    private record EditorValues(
            String equipment,
            String city,
            String loanDate,
            String address,
            String beneficiaryName,
            String responsibleDocument,
            String beneficiaryPhone,
            String responsibleName,
            String responsiblePhone) {}
}
