package dpanhan.desktop.ui;

import dpanhan.desktop.report.JasperLoanReport;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.swing.JRViewer;

final class ReportPreviewDialog extends JDialog {
    private final JasperPrint print;
    private final JasperLoanReport report = new JasperLoanReport();

    ReportPreviewDialog(Window owner, JasperPrint print) {
        super(owner, "Visualização do relatório", ModalityType.MODELESS);
        this.print = print;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(new JRViewer(print), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton printButton = new JButton("Imprimir…");
        printButton.addActionListener(event -> printReport());
        JButton saveButton = new JButton("Salvar PDF como…");
        saveButton.addActionListener(event -> savePdf());
        JButton closeButton = new JButton("Fechar");
        closeButton.addActionListener(event -> dispose());
        actions.add(printButton);
        actions.add(saveButton);
        actions.add(closeButton);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);
        LegacySwingStyle.packAndCenter(
                this, owner, new java.awt.Dimension(900, 680), new java.awt.Dimension(680, 500));
    }

    private void printReport() {
        try {
            JasperPrintManager.printReport(print, true);
        } catch (JRException exception) {
            showError("Não foi possível enviar o relatório para impressão.");
        }
    }

    private void savePdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Salvar relatório PDF como");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destination = withPdfExtension(chooser.getSelectedFile().toPath());
        if (java.nio.file.Files.exists(destination)
                && JOptionPane.showConfirmDialog(
                                this,
                                "O arquivo já existe. Deseja substituí-lo?",
                                "Confirmar substituição",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE)
                        != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            report.saveAsPdf(print, destination);
            JOptionPane.showMessageDialog(this, "O relatório PDF foi salvo no destino escolhido.");
        } catch (java.io.IOException | JRException exception) {
            showError("Não foi possível salvar o PDF no destino escolhido.");
        }
    }

    private static Path withPdfExtension(Path path) {
        String fileName = path.getFileName().toString();
        return fileName.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")
                ? path
                : path.resolveSibling(fileName + ".pdf");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Relatório", JOptionPane.ERROR_MESSAGE);
    }
}
