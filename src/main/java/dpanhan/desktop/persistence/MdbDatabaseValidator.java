package dpanhan.desktop.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class MdbDatabaseValidator {
    private static final String TABLE_NAME = "Empresta";
    private static final List<String> REQUIRED_COLUMNS = List.of(
            "Id",
            "Aparelho",
            "Nome",
            "Endereco",
            "Cidade",
            "RG",
            "Telefone",
            "Responsavel",
            "TelefoneResponsavel",
            "DataEmprestimo");

    public void validate(Path selectedFile) throws DatabaseValidationException {
        Path database = selectedFile.toAbsolutePath().normalize();
        if (!Files.isRegularFile(database) || !Files.isReadable(database)) {
            throw new DatabaseValidationException(
                    "O arquivo MDB selecionado não existe ou não pode ser lido.");
        }

        try (Connection connection = DriverManager.getConnection("jdbc:ucanaccess://" + database)) {
            validateSchema(connection.getMetaData());
        } catch (SQLException exception) {
            throw new DatabaseValidationException(
                    "Não foi possível abrir ou validar o MDB selecionado. Verifique se ele é um Access válido e está disponível.",
                    exception);
        }
    }

    private static void validateSchema(DatabaseMetaData metadata) throws SQLException, DatabaseValidationException {
        String actualTableName = findTable(metadata);
        if (actualTableName == null) {
            throw new DatabaseValidationException(
                    "O MDB não contém a tabela esperada Empresta.");
        }

        Set<String> actualColumns = new HashSet<>();
        try (ResultSet columns = metadata.getColumns(null, null, actualTableName, null)) {
            while (columns.next()) {
                actualColumns.add(columns.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
            }
        }

        List<String> missingColumns = new ArrayList<>();
        for (String column : REQUIRED_COLUMNS) {
            if (!actualColumns.contains(column.toLowerCase(Locale.ROOT))) {
                missingColumns.add(column);
            }
        }
        if (!missingColumns.isEmpty()) {
            throw new DatabaseValidationException(
                    "A tabela Empresta não contém todos os campos esperados. Campos ausentes: "
                            + String.join(", ", missingColumns)
                            + ".");
        }
    }

    private static String findTable(DatabaseMetaData metadata) throws SQLException {
        try (ResultSet tables = metadata.getTables(null, null, null, new String[] {"TABLE"})) {
            while (tables.next()) {
                String name = tables.getString("TABLE_NAME");
                if (name != null && TABLE_NAME.equalsIgnoreCase(name)) {
                    return name;
                }
            }
        }
        return null;
    }
}
