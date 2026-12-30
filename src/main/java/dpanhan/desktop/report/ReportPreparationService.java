package dpanhan.desktop.report;

import java.io.IOException;
import java.sql.SQLException;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

public final class ReportPreparationService {
    private final JdbcLoanReportRepository repository;
    private final JasperLoanReport report;

    public ReportPreparationService(JdbcLoanReportRepository repository, JasperLoanReport report) {
        this.repository = repository;
        this.report = report;
    }

    public JasperPrint prepare(ReportCriteria criteria) throws SQLException, IOException, JRException {
        return report.createPrint(repository.findLoans(criteria), criteria.locationDate());
    }
}
