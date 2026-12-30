package dpanhan.desktop.ui;

import dpanhan.desktop.loan.Loan;
import dpanhan.desktop.loan.LoanPersistenceException;
import dpanhan.desktop.loan.LoanRepository;
import dpanhan.desktop.loan.LoanSummary;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

final class LoanManageDialog extends JDialog {
    private final LoanRepository repository;
    private final DefaultListModel<LoanSummary> listModel = new DefaultListModel<>();
    private final JList<LoanSummary> loanList = new JList<>(listModel);
    private final LoanEditorPanel editor = new LoanEditorPanel();
    private final JButton saveButton = new JButton("Gravar Alterações");
    private final JButton deleteButton = new JButton("Apagar Empréstimo");
    private final JButton closeButton = new JButton("Sair");
    private long loadedLoanId = -1;
    private boolean loadingList;
    private boolean busy;

    LoanManageDialog(Frame owner, LoanRepository repository) {
        super(owner, "Consulta, alteração e remoção de empréstimos", true);
        this.repository = repository;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(760, 780));
        setSize(900, 850);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        loanList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        loanList.setVisibleRowCount(6);
        JPanel listPanel = new JPanel(new BorderLayout(4, 4));
        listPanel.add(new javax.swing.JLabel("Empréstimos por nome e identificador:"), BorderLayout.NORTH);
        listPanel.add(new JScrollPane(loanList), BorderLayout.CENTER);
        add(listPanel, BorderLayout.NORTH);
        add(editor, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.add(saveButton);
        actions.add(deleteButton);
        actions.add(closeButton);
        add(actions, BorderLayout.SOUTH);

        loanList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !loadingList) {
                selectionChanged();
            }
        });
        editor.addChangeListener(this::updateButtons);
        saveButton.addActionListener(event -> saveChanges(false, null));
        deleteButton.addActionListener(event -> deleteSelected());
        closeButton.addActionListener(event -> requestClose());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                requestClose();
            }
        });
        updateButtons();
        reloadList(null, null);
    }

    private void selectionChanged() {
        LoanSummary selected = loanList.getSelectedValue();
        if (selected == null || selected.id() == loadedLoanId) {
            return;
        }
        if (loadedLoanId >= 0 && editor.isDirty()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Há alterações não gravadas. Deseja gravá-las antes de selecionar outro empréstimo?",
                    "Alterações pendentes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer == JOptionPane.CANCEL_OPTION || answer == JOptionPane.CLOSED_OPTION) {
                restoreLoadedSelection();
            } else if (answer == JOptionPane.YES_OPTION) {
                saveChanges(false, selected.id());
            } else {
                loadLoan(selected.id());
            }
        } else {
            loadLoan(selected.id());
        }
    }

    private void loadLoan(long id) {
        setBusy(true);
        new SwingWorker<Optional<Loan>, Void>() {
            @Override
            protected Optional<Loan> doInBackground() {
                return repository.findById(id);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    Optional<Loan> loan = get();
                    if (loan.isPresent()) {
                        editor.setLoan(loan.get());
                        loadedLoanId = id;
                    } else {
                        loadedLoanId = -1;
                        editor.reset();
                        showFailure("O empréstimo selecionado não está mais disponível.");
                        reloadList(null, null);
                    }
                    updateButtons();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showFailure("A consulta do empréstimo foi interrompida.");
                    restoreLoadedSelection();
                } catch (ExecutionException exception) {
                    showFailure(failureMessage(exception, "Não foi possível carregar o empréstimo selecionado."));
                    restoreLoadedSelection();
                }
            }
        }.execute();
    }

    private void saveChanges(boolean closeOnSuccess, Long selectAfterSave) {
        if (loadedLoanId < 0 || busy) {
            return;
        }

        Loan revised;
        try {
            revised = editor.toLoan(loadedLoanId);
        } catch (java.time.format.DateTimeParseException exception) {
            JOptionPane.showMessageDialog(this, "Informe uma data válida no formato dd/MM/aaaa.",
                    "Data inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                repository.update(revised);
                return null;
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    get();
                    editor.setLoan(revised);
                    loadedLoanId = revised.id();
                    if (closeOnSuccess) {
                        dispose();
                    } else {
                        reloadList(revised.id(), () -> {
                            if (selectAfterSave != null && selectAfterSave != revised.id()) {
                                selectLoan(selectAfterSave);
                            }
                        });
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showFailure("A gravação foi interrompida. Tente novamente.");
                } catch (ExecutionException exception) {
                    showFailure(failureMessage(exception,
                            "Não foi possível gravar as alterações. Verifique os dados e tente novamente."));
                } finally {
                    updateButtons();
                }
            }
        }.execute();
    }

    private void deleteSelected() {
        if (loadedLoanId < 0 || busy) {
            return;
        }
        String confirmation = editor.isDirty()
                ? "Remover este empréstimo? As alterações não gravadas também serão descartadas."
                : "Deseja remover definitivamente o empréstimo selecionado?";
        int answer = JOptionPane.showConfirmDialog(this, confirmation, "Confirmar remoção",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        long id = loadedLoanId;
        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                repository.delete(id);
                return null;
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    get();
                    loadedLoanId = -1;
                    editor.reset();
                    reloadList(null, null);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showFailure("A remoção foi interrompida. Tente novamente.");
                } catch (ExecutionException exception) {
                    showFailure(failureMessage(exception, "Não foi possível remover o empréstimo selecionado."));
                }
            }
        }.execute();
    }

    private void reloadList(Long selectedId, Runnable afterReload) {
        setBusy(true);
        new SwingWorker<List<LoanSummary>, Void>() {
            @Override
            protected List<LoanSummary> doInBackground() {
                return repository.list();
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    List<LoanSummary> loans = get();
                    loadingList = true;
                    listModel.clear();
                    loans.forEach(listModel::addElement);
                    if (selectedId != null) {
                        for (int index = 0; index < listModel.size(); index++) {
                            if (listModel.get(index).id() == selectedId) {
                                loanList.setSelectedIndex(index);
                                break;
                            }
                        }
                    }
                    loadingList = false;
                    if (afterReload != null) {
                        afterReload.run();
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showFailure("A atualização da lista foi interrompida.");
                } catch (ExecutionException exception) {
                    showFailure(failureMessage(exception, "Não foi possível atualizar a lista de empréstimos."));
                } finally {
                    loadingList = false;
                    updateButtons();
                }
            }
        }.execute();
    }

    private void selectLoan(long id) {
        for (int index = 0; index < listModel.size(); index++) {
            if (listModel.get(index).id() == id) {
                loanList.setSelectedIndex(index);
                loanList.ensureIndexIsVisible(index);
                return;
            }
        }
    }

    private void restoreLoadedSelection() {
        loadingList = true;
        if (loadedLoanId >= 0) {
            selectLoan(loadedLoanId);
        } else {
            loanList.clearSelection();
        }
        loadingList = false;
    }

    private void requestClose() {
        if (busy) {
            return;
        }
        if (!editor.isDirty()) {
            dispose();
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Há alterações não gravadas. Deseja gravá-las antes de sair?",
                "Alterações pendentes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            saveChanges(true, null);
        } else if (answer == JOptionPane.NO_OPTION) {
            dispose();
        }
    }

    private void setBusy(boolean value) {
        busy = value;
        loanList.setEnabled(!value);
        editor.setEditable(!value && loadedLoanId >= 0);
        closeButton.setEnabled(!value);
        updateButtons();
    }

    private void updateButtons() {
        editor.setEditable(!busy && loadedLoanId >= 0);
        saveButton.setEnabled(!busy && loadedLoanId >= 0 && editor.isDirty());
        deleteButton.setEnabled(!busy && loadedLoanId >= 0);
    }

    private void showFailure(String message) {
        JOptionPane.showMessageDialog(this, message, "Operação de empréstimo", JOptionPane.ERROR_MESSAGE);
    }

    private static String failureMessage(ExecutionException exception, String fallback) {
        Throwable cause = exception.getCause();
        return cause instanceof LoanPersistenceException ? cause.getMessage() : fallback;
    }
}
