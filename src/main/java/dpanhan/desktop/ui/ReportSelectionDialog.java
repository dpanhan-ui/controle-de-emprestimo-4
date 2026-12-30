package dpanhan.desktop.ui;

import dpanhan.desktop.report.JasperLoanReport;
import dpanhan.desktop.report.JdbcLoanReportRepository;
import dpanhan.desktop.report.LoanReportRow;
import dpanhan.desktop.report.ReportCriteria;
import dpanhan.desktop.report.ReportOrder;
import dpanhan.desktop.report.ReportPreparationService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

public final class ReportSelectionDialog extends JDialog {
    private final JdbcLoanReportRepository repository;
    private final ReportPreparationService preparationService;
    private final LoanSelectionTableModel tableModel = new LoanSelectionTableModel();
    private final JButton previewButton = new JButton("Visualizar relatório");
    private final JComboBox<ReportOrder> order = new JComboBox<>(ReportOrder.values());
    private final JTextField locationDate = new JTextField("Amparo, ", 30);

    public ReportSelectionDialog(java.awt.Window owner, JdbcLoanReportRepository repository) {
        super(owner, "Preparar relatório", ModalityType.APPLICATION_MODAL);
        this.repository = repository;
        this.preparationService = new ReportPreparationService(repository, new JasperLoanReport());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 500));
        setSize(900, 600);
        setLocationRelativeTo(owner);
        setContentPane(createContent());
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent event) {
                loadLoans();
            }
        });
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

        JLabel selectionHint = new JLabel(
                "Marque os empréstimos desejados; sem itens marcados, o relatório inclui todos.");
        content.add(selectionHint, BorderLayout.NORTH);

        JTable loansTable = new JTable(tableModel);
        loansTable.setFillsViewportHeight(true);
        loansTable.setAutoCreateRowSorter(true);
        content.add(new JScrollPane(loansTable), BorderLayout.CENTER);

        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        options.add(new JLabel("Ordenação:"));
        options.add(order);
        options.add(new JLabel("Local e data:"));
        options.add(locationDate);

        JPanel actions = new JPanel(new BorderLayout());
        actions.add(options, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(event -> dispose());
        previewButton.setEnabled(false);
        previewButton.addActionListener(event -> preview());
        buttons.add(cancelButton);
        buttons.add(previewButton);
        actions.add(buttons, BorderLayout.SOUTH);
        content.add(actions, BorderLayout.SOUTH);
        return content;
    }

    private void loadLoans() {
        previewButton.setEnabled(false);
        new SwingWorker<List<LoanReportRow>, Void>() {
            @Override
            protected List<LoanReportRow> doInBackground() throws SQLException {
                return repository.findLoans(new ReportCriteria(Set.of(), ReportOrder.NAME, ""));
            }

            @Override
            protected void done() {
                try {
                    tableModel.setLoans(get());
                    previewButton.setEnabled(true);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("A leitura dos empréstimos foi interrompida.");
                } catch (ExecutionException exception) {
                    showError("Não foi possível carregar os empréstimos para o relatório.");
                }
            }
        }.execute();
    }

    private void preview() {
        Set<Long> selectedIds = tableModel.selectedLoanIds();
        ReportCriteria criteria = new ReportCriteria(
                selectedIds, (ReportOrder) order.getSelectedItem(), locationDate.getText());
        previewButton.setEnabled(false);
        new SwingWorker<JasperPrint, Void>() {
            @Override
            protected JasperPrint doInBackground() throws SQLException, IOException, JRException {
                return preparationService.prepare(criteria);
            }

            @Override
            protected void done() {
                previewButton.setEnabled(true);
                try {
                    new ReportPreviewDialog(ReportSelectionDialog.this, get()).setVisible(true);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("A preparação do relatório foi interrompida.");
                } catch (ExecutionException exception) {
                    showError("Não foi possível preparar o relatório selecionado.");
                }
            }
        }.execute();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Relatório", JOptionPane.ERROR_MESSAGE);
    }

    private static final class LoanSelectionTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Incluir", "Beneficiário", "Aparelho", "Data do empréstimo"};
        private final List<LoanReportRow> loans = new ArrayList<>();
        private final Set<Long> selectedLoanIds = new HashSet<>();

        @Override
        public int getRowCount() {
            return loans.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnIndex == 0 ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return columnIndex == 0;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            LoanReportRow loan = loans.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> selectedLoanIds.contains(loan.id());
                case 1 -> loan.beneficiaryName();
                case 2 -> loan.device();
                case 3 -> loan.loanDate() == null ? "" : loan.loanDate().toString();
                default -> throw new IndexOutOfBoundsException("Coluna inválida.");
            };
        }

        @Override
        public void setValueAt(Object value, int rowIndex, int columnIndex) {
            if (columnIndex == 0) {
                long loanId = loans.get(rowIndex).id();
                if (Boolean.TRUE.equals(value)) {
                    selectedLoanIds.add(loanId);
                } else {
                    selectedLoanIds.remove(loanId);
                }
                fireTableCellUpdated(rowIndex, columnIndex);
            }
        }

        private void setLoans(List<LoanReportRow> rows) {
            loans.clear();
            loans.addAll(rows);
            selectedLoanIds.clear();
            fireTableDataChanged();
        }

        private Set<Long> selectedLoanIds() {
            return Set.copyOf(selectedLoanIds);
        }
    }
}
