package dpanhan.desktop.report;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Set;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class ReportPreparationServiceTest {
    @Test
    void pdfContainsOnlySelectedSyntheticLoansInTheRequestedOrder() throws Exception {
        String databaseUrl = "jdbc:h2:mem:report-pipeline;DB_CLOSE_DELAY=-1";
        try (Connection connection = DriverManager.getConnection(databaseUrl);
                Statement schema = connection.createStatement()) {
            schema.execute("""
                    CREATE TABLE Empresta (
                        Id INTEGER PRIMARY KEY,
                        Aparelho VARCHAR(80),
                        Nome VARCHAR(80),
                        Endereco VARCHAR(120),
                        Cidade VARCHAR(80),
                        RG VARCHAR(30),
                        Telefone VARCHAR(30),
                        Responsavel VARCHAR(80),
                        TelefoneResponsavel VARCHAR(30),
                        DataEmprestimo DATE
                    )
                    """);
            insertLoan(connection, 11, "TESTE-A", LocalDate.of(2024, 1, 1));
            insertLoan(connection, 12, "TESTE-B", LocalDate.of(2024, 2, 1));
            insertLoan(connection, 13, "TESTE-C", LocalDate.of(2024, 3, 1));
        }

        var repository = new JdbcLoanReportRepository(() -> DriverManager.getConnection(databaseUrl));
        var service = new ReportPreparationService(repository, new JasperLoanReport());
        var print = service.prepare(new ReportCriteria(
                Set.of(11L, 13L), ReportOrder.NEWEST_DATE, "Cidade de teste, 30 de dezembro de 2026"));
        Path destination = Path.of("build", "reports", "selected-synthetic-loans.pdf");
        Files.deleteIfExists(destination);
        servicePdfExport(print, destination);

        try (var pdf = Loader.loadPDF(Files.readAllBytes(destination))) {
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("TESTE-C"));
            assertTrue(text.contains("TESTE-A"));
            assertFalse(text.contains("TESTE-B"));
            assertTrue(text.indexOf("TESTE-C") < text.indexOf("TESTE-A"));
        }
    }

    private static void insertLoan(Connection connection, int id, String name, LocalDate date) throws Exception {
        try (PreparedStatement insert = connection.prepareStatement("""
                INSERT INTO Empresta
                (Id, Aparelho, Nome, Endereco, Cidade, RG, Telefone, Responsavel, TelefoneResponsavel, DataEmprestimo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            insert.setInt(1, id);
            insert.setString(2, "Aparelho de teste");
            insert.setString(3, name);
            insert.setString(4, "Endereço sintético");
            insert.setString(5, "Cidade sintética");
            insert.setString(6, "RG sintético");
            insert.setString(7, "Telefone sintético");
            insert.setString(8, "Responsável sintético");
            insert.setString(9, "Telefone sintético");
            insert.setObject(10, date);
            insert.executeUpdate();
        }
    }

    private static void servicePdfExport(net.sf.jasperreports.engine.JasperPrint print, Path destination)
            throws Exception {
        new JasperLoanReport().saveAsPdf(print, destination);
    }
}
