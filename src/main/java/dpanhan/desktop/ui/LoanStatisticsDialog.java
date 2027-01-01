package dpanhan.desktop.ui;

import dpanhan.desktop.loan.EquipmentStatistic;
import dpanhan.desktop.loan.LoanPersistenceException;
import dpanhan.desktop.loan.LoanRepository;
import dpanhan.desktop.loan.LoanStatistics;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

final class LoanStatisticsDialog extends JDialog {
    private final LoanRepository repository;
    private final JTextArea statistics = new JTextArea();
    private final JLabel total = new JLabel("Calculando...");

    LoanStatisticsDialog(Frame owner, LoanRepository repository) {
        super(owner, "Estatísticas por aparelho", true);
        this.repository = repository;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        statistics.setEditable(false);
        statistics.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        statistics.setRows(9);
        statistics.setColumns(44);
        add(new JScrollPane(statistics), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(total, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Fechar");
        actions.add(close);
        close.addActionListener(event -> dispose());
        footer.add(actions, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        LegacySwingStyle.packAndCenter(
                this, owner, new Dimension(727, 695), new Dimension(560, 440));
        loadStatistics();
    }

    private void loadStatistics() {
        new SwingWorker<LoanStatistics, Void>() {
            @Override
            protected LoanStatistics doInBackground() {
                return repository.statistics();
            }

            @Override
            protected void done() {
                try {
                    LoanStatistics result = get();
                    StringBuilder lines = new StringBuilder("Aparelho                         Qtde\n\n");
                    for (EquipmentStatistic item : result.byEquipment()) {
                        lines.append(String.format("%-30s %5d%n",
                                item.equipment() == null ? "" : item.equipment().trim(),
                                item.count()));
                    }
                    statistics.setText(lines.toString());
                    total.setText("Total de empréstimos: " + result.totalLoans());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showFailure("O cálculo das estatísticas foi interrompido.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    showFailure(cause instanceof LoanPersistenceException
                            ? cause.getMessage()
                            : "Não foi possível calcular as estatísticas.");
                }
            }
        }.execute();
    }

    private void showFailure(String message) {
        statistics.setText("");
        total.setText("Estatísticas indisponíveis.");
        javax.swing.JOptionPane.showMessageDialog(this, message, "Falha nas estatísticas",
                javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
