package dpanhan.desktop.report;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class JdbcLoanReportRepository {
    private static final String SELECT_COLUMNS = """
            SELECT Id, Aparelho, Nome, Endereco, Cidade, RG, Telefone,
                   Responsavel, TelefoneResponsavel, DataEmprestimo
            FROM Empresta
            """;

    private final ReportConnectionProvider connectionProvider;

    public JdbcLoanReportRepository(ReportConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public List<LoanReportRow> findLoans(ReportCriteria criteria) throws SQLException {
        List<Long> selectedIds = criteria.selectedLoanIds().stream().sorted().toList();
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);
        if (!selectedIds.isEmpty()) {
            sql.append(" WHERE Id IN (")
                    .append(selectedIds.stream().map(id -> "?").collect(Collectors.joining(", ")))
                    .append(')');
        }
        sql.append(" ORDER BY ").append(orderBy(criteria.order()));

        try (Connection connection = connectionProvider.open();
                PreparedStatement query = connection.prepareStatement(sql.toString())) {
            for (int index = 0; index < selectedIds.size(); index++) {
                query.setLong(index + 1, selectedIds.get(index));
            }
            try (ResultSet results = query.executeQuery()) {
                List<LoanReportRow> loans = new ArrayList<>();
                while (results.next()) {
                    loans.add(new LoanReportRow(
                            results.getLong("Id"),
                            results.getString("Aparelho"),
                            results.getString("Nome"),
                            results.getString("Endereco"),
                            results.getString("Cidade"),
                            results.getString("RG"),
                            results.getString("Telefone"),
                            results.getString("Responsavel"),
                            results.getString("TelefoneResponsavel"),
                            loanDate(results.getObject("DataEmprestimo"))));
                }
                return List.copyOf(loans);
            }
        }
    }

    private static LocalDate loanDate(Object value) throws SQLException {
        return switch (value) {
            case null -> null;
            case LocalDate date -> date;
            case LocalDateTime dateTime -> dateTime.toLocalDate();
            case Timestamp timestamp -> timestamp.toLocalDateTime().toLocalDate();
            case java.sql.Date date -> date.toLocalDate();
            case java.util.Date date -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            case String date -> parseDate(date);
            default -> throw new SQLException("O campo DataEmprestimo possui um formato não reconhecido.");
        };
    }

    private static LocalDate parseDate(String value) throws SQLException {
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(normalized);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(
                        normalized,
                        DateTimeFormatter.ofPattern("d/M/uuuu", Locale.forLanguageTag("pt-BR"))
                                .withResolverStyle(ResolverStyle.STRICT));
            } catch (DateTimeParseException exception) {
                throw new SQLException("O campo DataEmprestimo contém uma data não reconhecida.", exception);
            }
        }
    }

    private static String orderBy(ReportOrder order) {
        return switch (order) {
            case NAME -> "Nome, Aparelho, Id";
            case DEVICE -> "Aparelho, Nome, Id";
            case OLDEST_DATE -> "DataEmprestimo, Nome, Aparelho, Id";
            case NEWEST_DATE -> "DataEmprestimo DESC, Nome, Aparelho, Id";
        };
    }
}
