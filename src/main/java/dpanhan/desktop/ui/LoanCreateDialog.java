package dpanhan.desktop.ui;

import dpanhan.desktop.loan.Loan;
import dpanhan.desktop.loan.LoanPersistenceException;
import dpanhan.desktop.loan.LoanRepository;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

final class LoanCreateDialog extends JDialog {
    private final LoanRepository repository;
    private final LoanEditorPanel editor = new LoanEditorPanel();
    private final JButton saveButton = new JButton("Gravar Dados");
    private final JButton clearButton = new JButton("Limpar Campos");
    private final JButton closeButton = new JButton("Sair");
    private boolean closeAfterSave;
    private boolean saving;

    LoanCreateDialog(Frame owner, LoanRepository repository) {
        super(owner, "Cadastro de Empréstimo", true);
        this.repository = repository;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(560, 690));
        setSize(650, 760);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        add(editor, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(saveButton);
        actions.add(clearButton);
        actions.add(closeButton);
        add(actions, BorderLayout.SOUTH);

        saveButton.addActionListener(event -> save(false));
        clearButton.addActionListener(event -> editor.reset());
        closeButton.addActionListener(event -> requestClose());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                requestClose();
            }
        });
    }

    private void save(boolean closeOnSuccess) {
        Loan loan;
        try {
            loan = editor.toLoan(0);
        } catch (java.time.format.DateTimeParseException exception) {
            JOptionPane.showMessageDialog(this, "Informe uma data válida no formato dd/MM/aaaa.",
                    "Data inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        closeAfterSave = closeOnSuccess;
        setSaving(true);
        new SwingWorker<Long, Void>() {
            @Override
            protected Long doInBackground() {
                return repository.create(loan);
            }

            @Override
            protected void done() {
                setSaving(false);
                try {
                    get();
                    editor.reset();
                    if (closeAfterSave) {
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(LoanCreateDialog.this,
                                "Empréstimo cadastrado com sucesso.", "Cadastro", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showFailure("O cadastro foi interrompido. Tente novamente.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    showFailure(cause instanceof LoanPersistenceException
                            ? cause.getMessage()
                            : "Não foi possível cadastrar o empréstimo.");
                }
            }
        }.execute();
    }

    private void requestClose() {
        if (saving || !editor.hasInput()) {
            if (!saving) {
                dispose();
            }
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Há dados não gravados. Deseja salvar antes de sair?",
                "Dados não gravados", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            save(true);
        } else if (answer == JOptionPane.NO_OPTION) {
            dispose();
        }
    }

    private void setSaving(boolean value) {
        saving = value;
        editor.setEditable(!value);
        saveButton.setEnabled(!value);
        clearButton.setEnabled(!value);
        closeButton.setEnabled(!value);
    }

    private void showFailure(String message) {
        JOptionPane.showMessageDialog(this, message, "Falha no cadastro", JOptionPane.ERROR_MESSAGE);
    }
}
