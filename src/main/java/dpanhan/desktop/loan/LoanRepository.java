package dpanhan.desktop.loan;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class LoanRepository {
    private static final String COLUMNS = "Id, Aparelho, Cidade, DataEmprestimo, Endereco, Nome, RG, "
            + "Telefone, Responsavel, TelefoneResponsavel";
    private static final String INSERT = "INSERT INTO Empresta "
            + "(Aparelho, Cidade, DataEmprestimo, Endereco, Nome, RG, Telefone, Responsavel, "
            + "TelefoneResponsavel) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE Empresta SET Aparelho = ?, Cidade = ?, DataEmprestimo = ?, "
            + "Endereco = ?, Nome = ?, RG = ?, Telefone = ?, Responsavel = ?, TelefoneResponsavel = ? WHERE Id = ?";

    private final String connectionUrl;

    public LoanRepository(Path databasePath) {
        connectionUrl = "jdbc:ucanaccess://" + databasePath.toAbsolutePath().normalize();
    }

    public List<LoanSummary> list() {
        String sql = "SELECT Id, Nome FROM Empresta ORDER BY Nome, Id";
        try (Connection connection = open();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            List<LoanSummary> loans = new ArrayList<>();
            while (rows.next()) {
                String name = rows.getString("Nome");
                loans.add(new LoanSummary(rows.getLong("Id"), name == null ? "" : name));
            }
            return loans;
        } catch (SQLException exception) {
            throw failure("Não foi possível carregar a lista de empréstimos.", exception);
        }
    }

    public Optional<Loan> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM Empresta WHERE Id = ?";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readLoan(rows)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw failure("Não foi possível carregar o empréstimo selecionado.", exception);
        }
    }

    public long create(Loan loan) {
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(INSERT)) {
            bindLoan(statement, loan);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("The loan was not inserted.");
            }
            try (Statement identityStatement = connection.createStatement();
                    ResultSet identity = identityStatement.executeQuery("SELECT @@IDENTITY")) {
                if (!identity.next()) {
                    throw new SQLException("The inserted record identifier was not returned.");
                }
                long id = identity.getLong(1);
                if (identity.wasNull()) {
                    throw new SQLException("The inserted record identifier was not returned.");
                }
                return id;
            }
        } catch (SQLException exception) {
            throw failure("Não foi possível cadastrar o empréstimo. Verifique os dados e tente novamente.", exception);
        }
    }

    public void update(Loan loan) {
        String message = "Não foi possível gravar as alterações. Verifique os dados e tente novamente.";
        try (Connection connection = open(); PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            bindLoan(statement, loan);
            statement.setLong(10, loan.id());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("The selected record no longer exists.");
            }
        } catch (SQLException exception) {
            throw failure(message, exception);
        }
    }

    public void delete(long id) {
        try (Connection connection = open();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM Empresta WHERE Id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("The selected record no longer exists.");
            }
        } catch (SQLException exception) {
            throw failure("Não foi possível remover o empréstimo selecionado.", exception);
        }
    }

    public LoanStatistics statistics() {
        String countByEquipment = "SELECT Aparelho, Count(Aparelho) AS Total FROM Empresta "
                + "GROUP BY Aparelho ORDER BY Count(Aparelho), Aparelho";
        String totalCount = "SELECT Count(*) AS Total FROM Empresta";
        try (Connection connection = open();
                Statement equipmentStatement = connection.createStatement();
                ResultSet groupedRows = equipmentStatement.executeQuery(countByEquipment)) {
            List<EquipmentStatistic> groups = new ArrayList<>();
            while (groupedRows.next()) {
                groups.add(new EquipmentStatistic(groupedRows.getString("Aparelho"), groupedRows.getLong("Total")));
            }
            try (Statement totalStatement = connection.createStatement();
                    ResultSet totalRow = totalStatement.executeQuery(totalCount)) {
                return new LoanStatistics(groups, totalRow.next() ? totalRow.getLong("Total") : 0);
            }
        } catch (SQLException exception) {
            throw failure("Não foi possível calcular as estatísticas dos empréstimos.", exception);
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(connectionUrl);
    }

    private static void bindLoan(PreparedStatement statement, Loan loan) throws SQLException {
        statement.setString(1, loan.equipment());
        statement.setString(2, loan.city());
        if (loan.loanDate() == null) {
            statement.setNull(3, java.sql.Types.DATE);
        } else {
            statement.setDate(3, java.sql.Date.valueOf(loan.loanDate()));
        }
        statement.setString(4, loan.address());
        statement.setString(5, loan.beneficiaryName());
        statement.setString(6, loan.responsibleDocument());
        statement.setString(7, loan.beneficiaryPhone());
        statement.setString(8, loan.responsibleName());
        statement.setString(9, loan.responsiblePhone());
    }

    private static Loan readLoan(ResultSet row) throws SQLException {
        java.sql.Date sqlDate = row.getDate("DataEmprestimo");
        LocalDate date = sqlDate == null ? null : sqlDate.toLocalDate();
        return new Loan(
                row.getLong("Id"),
                row.getString("Aparelho"),
                row.getString("Cidade"),
                date,
                row.getString("Endereco"),
                row.getString("Nome"),
                row.getString("RG"),
                row.getString("Telefone"),
                row.getString("Responsavel"),
                row.getString("TelefoneResponsavel"));
    }

    private static LoanPersistenceException failure(String message, SQLException cause) {
        return new LoanPersistenceException(message, cause);
    }
}
