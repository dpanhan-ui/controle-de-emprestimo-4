package dpanhan.desktop.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoanReportRepositoryTest {
    private static final String DATABASE_URL = "jdbc:h2:mem:loan-report;DB_CLOSE_DELAY=-1";
    private final JdbcLoanReportRepository repository =
            new JdbcLoanReportRepository(() -> DriverManager.getConnection(DATABASE_URL));

    @BeforeEach
    void prepareSyntheticLoans() throws Exception {
        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
                Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS Empresta");
            statement.execute("""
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
            insertLoan(connection, 11, "Cadeira", "TESTE-B", LocalDate.of(2024, 3, 1));
            insertLoan(connection, 12, "Andador", "TESTE-A", LocalDate.of(2024, 2, 1));
            insertLoan(connection, 13, "Cadeira", "TESTE-C", LocalDate.of(2024, 1, 1));
        }
    }

    @Test
    void emptySelectionIncludesEveryLoanInTheSelectedOrder() throws Exception {
        var loans = repository.findLoans(new ReportCriteria(Set.of(), ReportOrder.NAME, "Cidade Teste"));

        assertEquals(
                java.util.List.of("TESTE-A", "TESTE-B", "TESTE-C"),
                loans.stream().map(LoanReportRow::beneficiaryName).toList());
    }

    @Test
    void selectedLoansAreLimitedAndOrderedNewestFirst() throws Exception {
        var loans = repository.findLoans(new ReportCriteria(Set.of(11L, 13L), ReportOrder.NEWEST_DATE, ""));

        assertEquals(
                java.util.List.of(11L, 13L),
                loans.stream().map(LoanReportRow::id).toList());
    }

    @Test
    void aSingleSelectedLoanIsReturnedAlone() throws Exception {
        var loans = repository.findLoans(new ReportCriteria(Set.of(12L), ReportOrder.NAME, ""));

        assertEquals(java.util.List.of(12L), loans.stream().map(LoanReportRow::id).toList());
    }

    @Test
    void deviceAndOldestDateOrdersAreAvailable() throws Exception {
        var byDevice = repository.findLoans(new ReportCriteria(Set.of(), ReportOrder.DEVICE, ""));
        var oldestFirst = repository.findLoans(new ReportCriteria(Set.of(), ReportOrder.OLDEST_DATE, ""));

        assertEquals(
                java.util.List.of(12L, 11L, 13L),
                byDevice.stream().map(LoanReportRow::id).toList());
        assertEquals(
                java.util.List.of(13L, 12L, 11L),
                oldestFirst.stream().map(LoanReportRow::id).toList());
    }

    @Test
    void localizedTextDatesCanBeDisplayedWithoutAssumingTheColumnType() throws Exception {
        try (Connection connection = DriverManager.getConnection(DATABASE_URL);
                Statement schema = connection.createStatement()) {
            schema.execute("ALTER TABLE Empresta ALTER COLUMN DataEmprestimo SET DATA TYPE VARCHAR(30)");
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE Empresta SET DataEmprestimo = ? WHERE Id = ?")) {
                update.setString(1, "5/6/2024");
                update.setInt(2, 11);
                update.executeUpdate();
            }
        }

        var loans = repository.findLoans(new ReportCriteria(Set.of(11L), ReportOrder.NAME, ""));

        assertEquals(LocalDate.of(2024, 6, 5), loans.getFirst().loanDate());
    }

    private static void insertLoan(Connection connection, int id, String device, String name, LocalDate date)
            throws Exception {
        try (PreparedStatement insert = connection.prepareStatement("""
                INSERT INTO Empresta
                (Id, Aparelho, Nome, Endereco, Cidade, RG, Telefone, Responsavel, TelefoneResponsavel, DataEmprestimo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            insert.setInt(1, id);
            insert.setString(2, device);
            insert.setString(3, name);
            insert.setString(4, "Endereço de teste");
            insert.setString(5, "Cidade de teste");
            insert.setString(6, "RG de teste");
            insert.setString(7, "Telefone teste");
            insert.setString(8, "Responsável teste");
            insert.setString(9, "Telefone responsável teste");
            insert.setObject(10, date);
            insert.executeUpdate();
        }
    }
}
