package dpanhan.desktop.report;

import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;

public final class JasperLoanReport {
    private static final String TEMPLATE = "/reports/loan-report.jrxml";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public JasperPrint createPrint(List<LoanReportRow> loans, String locationDate) throws IOException, JRException {
        JasperReport template = compileTemplate();
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("LOCATION_DATE", locationDate == null ? "" : locationDate);
        parameters.put("INSTITUTIONAL_LOGO", loadInstitutionalLogo());
        return JasperFillManager.fillReport(
                template, parameters, new JRMapCollectionDataSource(toReportRows(loans)));
    }

    public void saveAsPdf(JasperPrint print, Path destination) throws IOException, JRException {
        Path normalized = destination.toAbsolutePath().normalize();
        if (normalized.getParent() != null) {
            Files.createDirectories(normalized.getParent());
        }
        JasperExportManager.exportReportToPdfFile(print, normalized.toString());
    }

    private static JasperReport compileTemplate() throws IOException, JRException {
        try (InputStream template = JasperLoanReport.class.getResourceAsStream(TEMPLATE)) {
            if (template == null) {
                throw new IOException("O modelo JasperReports do relatório não está disponível.");
            }
            return JasperCompileManager.compileReport(template);
        }
    }

    private static Image loadInstitutionalLogo() throws IOException {
        try (InputStream logo = JasperLoanReport.class.getResourceAsStream("/reports/lions-logo.png")) {
            if (logo == null) {
                throw new IOException("O logo institucional do relatório não está disponível.");
            }
            Image image = ImageIO.read(logo);
            if (image == null) {
                throw new IOException("O logo institucional do relatório não pôde ser lido.");
            }
            return image;
        }
    }

    private static List<Map<String, ?>> toReportRows(List<LoanReportRow> loans) {
        List<Map<String, ?>> rows = new ArrayList<>(loans.size());
        for (LoanReportRow loan : loans) {
            Map<String, Object> row = new HashMap<>();
            row.put("device", loan.device());
            row.put("beneficiaryName", loan.beneficiaryName());
            row.put("address", loan.address());
            row.put("city", loan.city());
            row.put("responsibleDocument", loan.responsibleDocument());
            row.put("beneficiaryPhone", loan.beneficiaryPhone());
            row.put("responsibleName", loan.responsibleName());
            row.put("responsiblePhone", loan.responsiblePhone());
            row.put("loanDate", loan.loanDate() == null ? "" : DATE_FORMAT.format(loan.loanDate()));
            rows.add(row);
        }
        return rows;
    }
}
