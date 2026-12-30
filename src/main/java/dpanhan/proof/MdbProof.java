package dpanhan.proof;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class MdbProof {
    private static final String TABLE_NAME = "Empresta";
    private static final LocalDateTime INITIAL_DATE = LocalDateTime.of(2001, 2, 3, 4, 5, 6);
    private static final LocalDateTime UPDATED_DATE = LocalDateTime.of(2001, 2, 4, 4, 5, 6);

    private MdbProof() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Pass the path to a disposable MDB copy; never pass the original database.");
        }

        Result result = verify(Path.of(args[0]));
        System.out.println("UCanAccess proof: PASS");
        System.out.println("Table: " + result.tableName());
        System.out.println("Columns: " + String.join(", ", result.columns()));
        System.out.println("Indexes: " + String.join(", ", result.indexes()));
        System.out.println("Rows before/after: " + result.initialRowCount() + "/" + result.finalRowCount());
        System.out.println("Read/write/update/delete, date/text round trip, reopen, schema, and integrity checks: PASS");
    }

    public static Result verify(Path copy) throws SQLException, IOException {
        Path database = copy.toAbsolutePath().normalize();
        if (!"Empr-proof-copy.mdb".equals(database.getFileName().toString())) {
            throw new IllegalArgumentException("Only a disposable Empr-proof-copy.mdb may be tested.");
        }
        if (!Files.isRegularFile(database) || Files.size(database) == 0) {
            throw new IllegalArgumentException("The disposable MDB copy must be an existing non-empty file.");
        }

        String url = "jdbc:ucanaccess://" + database;
        Schema initialSchema;
        Snapshot initialSnapshot;
        try (Connection connection = DriverManager.getConnection(url)) {
            initialSchema = inspectSchema(connection);
            initialSnapshot = snapshot(connection);
        }
        long initialRows = initialSnapshot.rowCount();

        Map<Column, Object> row = syntheticRow(initialSchema.columns());
        Column updateColumn = findUpdateColumn(initialSchema.columns(), row);
        boolean dateRoundTripVerified = row.values().stream()
                .anyMatch(value -> value instanceof Date || value instanceof Timestamp);
        boolean accentAndApostropheVerified = row.values().stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .anyMatch(MdbProof::containsAccentAndApostrophe);
        if (!dateRoundTripVerified || !accentAndApostropheVerified) {
            throw new SQLException("The MDB schema cannot exercise the required date and text round trips.");
        }
        Object originalUpdateValue = row.get(updateColumn);
        Object updatedValue = updatedValue(updateColumn, originalUpdateValue);
        if (originalUpdateValue.equals(updatedValue)) {
            throw new SQLException("The selected test field could not be changed.");
        }

        boolean insertVerified = false;
        boolean updateVerified = false;
        boolean deleteVerified = false;
        try (Connection connection = DriverManager.getConnection(url)) {
            connection.setAutoCommit(false);
            try {
                insertRow(connection, row);
                insertVerified = findRow(connection, row);
                if (!insertVerified) {
                    throw new SQLException("The synthetic row could not be read after insertion.");
                }

                updateRow(connection, row, updateColumn, updatedValue);
                row.put(updateColumn, updatedValue);
                updateVerified = findRow(connection, row);
                if (!updateVerified) {
                    throw new SQLException("The synthetic row could not be read after update.");
                }

                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }

        boolean reopenVerified;
        try (Connection connection = DriverManager.getConnection(url)) {
            reopenVerified = findRow(connection, row);
            if (!reopenVerified) {
                throw new SQLException("The updated synthetic row did not survive close and reopen.");
            }
            connection.setAutoCommit(false);
            try {
                deleteVerified = deleteRow(connection, row) == 1;
                if (!deleteVerified) {
                    throw new SQLException("The synthetic row could not be removed after reopening.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }

        Schema finalSchema;
        Snapshot finalSnapshot;
        try (Connection connection = DriverManager.getConnection(url)) {
            finalSchema = inspectSchema(connection);
            finalSnapshot = snapshot(connection);
        }
        long finalRows = finalSnapshot.rowCount();

        boolean schemaUnchanged = initialSchema.equals(finalSchema);
        boolean recordsUnchanged = Arrays.equals(initialSnapshot.digest(), finalSnapshot.digest());
        boolean integrityVerified = finalRows == initialRows && recordsUnchanged;
        if (!schemaUnchanged || !integrityVerified) {
            throw new SQLException("MDB schema or table contents changed after reopening the disposable copy.");
        }
        return new Result(
                TABLE_NAME,
                initialSchema.columns().stream().map(Column::summary).toList(),
                initialSchema.indexes().stream().map(Index::summary).toList(),
                initialRows,
                finalRows,
                insertVerified,
                updateVerified,
                deleteVerified,
                reopenVerified,
                schemaUnchanged,
                integrityVerified,
                recordsUnchanged,
                dateRoundTripVerified,
                accentAndApostropheVerified);
    }

    private static Schema inspectSchema(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        String actualTableName = null;
        try (ResultSet tables = metadata.getTables(null, null, null, new String[] {"TABLE"})) {
            while (tables.next()) {
                String name = tables.getString("TABLE_NAME");
                if (name != null && TABLE_NAME.equalsIgnoreCase(name)) {
                    actualTableName = name;
                    break;
                }
            }
        }
        if (actualTableName == null) {
            throw new SQLException("The expected table Empresta was not found.");
        }

        List<String> primaryKeys = new ArrayList<>();
        try (ResultSet keys = metadata.getPrimaryKeys(null, null, actualTableName)) {
            while (keys.next()) {
                primaryKeys.add(keys.getString("COLUMN_NAME"));
            }
        }
        HashSet<String> keyNames = new HashSet<>(primaryKeys);
        List<Column> columnsWithKeys = new ArrayList<>();
        try (ResultSet result = metadata.getColumns(null, null, actualTableName, null)) {
            while (result.next()) {
                String name = result.getString("COLUMN_NAME");
                columnsWithKeys.add(new Column(
                        name,
                        result.getInt("ORDINAL_POSITION"),
                        result.getInt("DATA_TYPE"),
                        result.getString("TYPE_NAME"),
                        result.getInt("COLUMN_SIZE"),
                        result.getInt("NULLABLE"),
                        isYes(result.getString("IS_AUTOINCREMENT")),
                        isYes(result.getString("IS_GENERATEDCOLUMN")),
                        keyNames.contains(name)));
            }
        }
        columnsWithKeys.sort(Comparator.comparingInt(Column::ordinal));
        if (columnsWithKeys.isEmpty()) {
            throw new SQLException("The expected table has no readable column metadata.");
        }
        List<Index> indexes = new ArrayList<>();
        try (ResultSet result = metadata.getIndexInfo(null, null, actualTableName, false, false)) {
            while (result.next()) {
                if (result.getShort("TYPE") == DatabaseMetaData.tableIndexStatistic) {
                    continue;
                }
                String indexName = result.getString("INDEX_NAME");
                String columnName = result.getString("COLUMN_NAME");
                if (indexName != null && columnName != null) {
                    indexes.add(new Index(
                            indexName,
                            result.getBoolean("NON_UNIQUE"),
                            columnName,
                            result.getShort("ORDINAL_POSITION"),
                            result.getString("ASC_OR_DESC")));
                }
            }
        }
        indexes.sort(Comparator.comparing(Index::name).thenComparingInt(Index::ordinal));
        return new Schema(List.copyOf(columnsWithKeys), List.copyOf(primaryKeys), List.copyOf(indexes));
    }

    private static boolean isYes(String value) {
        return value != null && "YES".equalsIgnoreCase(value);
    }

    private static Snapshot snapshot(Connection connection) throws SQLException {
        List<byte[]> rowDigests = new ArrayList<>();
        try (PreparedStatement statement =
                        connection.prepareStatement("SELECT * FROM " + identifier(TABLE_NAME));
                ResultSet result = statement.executeQuery()) {
            int columnCount = result.getMetaData().getColumnCount();
            while (result.next()) {
                MessageDigest rowDigest = sha256();
                for (int column = 1; column <= columnCount; column++) {
                    Object value = result.getObject(column);
                    if (value == null) {
                        rowDigest.update((byte) 0);
                    } else {
                        rowDigest.update((byte) 1);
                        byte[] encoded = canonicalValue(value).getBytes(StandardCharsets.UTF_8);
                        rowDigest.update(ByteBuffer.allocate(Integer.BYTES).putInt(encoded.length).array());
                        rowDigest.update(encoded);
                    }
                }
                rowDigests.add(rowDigest.digest());
            }
        }
        rowDigests.sort(Arrays::compareUnsigned);
        MessageDigest tableDigest = sha256();
        tableDigest.update(ByteBuffer.allocate(Long.BYTES).putLong(rowDigests.size()).array());
        rowDigests.forEach(tableDigest::update);
        return new Snapshot(rowDigests.size(), tableDigest.digest());
    }

    private static MessageDigest sha256() throws SQLException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new SQLException("SHA-256 is unavailable for the in-memory integrity check.", exception);
        }
    }

    private static String canonicalValue(Object value) {
        if (value instanceof byte[] bytes) {
            return "B:" + java.util.Base64.getEncoder().encodeToString(bytes);
        }
        if (value instanceof BigDecimal decimal) {
            return "N:" + decimal.stripTrailingZeros().toPlainString();
        }
        return value.getClass().getName() + ":" + value;
    }

    private static Map<Column, Object> syntheticRow(List<Column> columns) throws SQLException {
        String token = UUID.randomUUID().toString().replace("-", "");
        Map<Column, Object> values = new LinkedHashMap<>();
        int ordinal = 0;
        boolean specialTextUsed = false;
        for (Column column : columns) {
            ordinal++;
            if (column.autoIncrement() || column.generated()) {
                continue;
            }
            boolean textColumn = isText(column.dataType());
            Object value = valueFor(column, token, ordinal, !specialTextUsed && textColumn);
            if (value == null) {
                if (column.nullable() == DatabaseMetaData.columnNoNulls) {
                    throw new SQLException(
                            "A required column has a type that cannot be populated safely: " + column.name());
                }
                continue;
            }
            if (value instanceof String text && containsAccentAndApostrophe(text)) {
                specialTextUsed = true;
            }
            values.put(column, value);
        }
        if (values.isEmpty() || !specialTextUsed) {
            throw new SQLException("No writable text column can verify accented characters and apostrophes.");
        }
        return values;
    }

    private static Object valueFor(Column column, String token, int ordinal, boolean specialTextAllowed)
            throws SQLException {
        return switch (column.dataType()) {
            case Types.CHAR, Types.VARCHAR, Types.LONGVARCHAR, Types.NCHAR, Types.NVARCHAR, Types.LONGNVARCHAR ->
                textValue(column, token, ordinal, specialTextAllowed);
            case Types.DATE -> Date.valueOf(INITIAL_DATE.toLocalDate());
            case Types.TIMESTAMP, Types.TIMESTAMP_WITH_TIMEZONE -> Timestamp.valueOf(INITIAL_DATE);
            case Types.TIME, Types.TIME_WITH_TIMEZONE -> Time.valueOf(INITIAL_DATE.toLocalTime());
            case Types.BIT, Types.BOOLEAN -> Boolean.FALSE;
            case Types.TINYINT -> (byte) 7;
            case Types.SMALLINT -> (short) 700;
            case Types.INTEGER -> 700_000 + ordinal;
            case Types.BIGINT -> 7_000_000L + ordinal;
            case Types.REAL -> 70.5f + ordinal;
            case Types.FLOAT, Types.DOUBLE -> 700.5d + ordinal;
            case Types.NUMERIC, Types.DECIMAL -> BigDecimal.valueOf(700, 1).add(BigDecimal.valueOf(ordinal));
            default -> null;
        };
    }

    private static String textValue(Column column, String token, int ordinal, boolean specialAllowed)
            throws SQLException {
        if (column.size() <= 0) {
            throw new SQLException("A text column has no usable declared size: " + column.name());
        }
        String candidate = specialAllowed ? "Prova 'á' " + token : "Probe-" + ordinal + "-" + token;
        if (specialAllowed && column.size() >= 3) {
            return candidate.substring(0, Math.min(candidate.length(), column.size()));
        }
        String fallback = "Probe-" + ordinal + "-" + token;
        return fallback.substring(0, Math.min(fallback.length(), column.size()));
    }

    private static Column findUpdateColumn(List<Column> columns, Map<Column, Object> row) throws SQLException {
        for (Column column : columns) {
            if (row.containsKey(column)
                    && !column.primaryKey()
                    && (isText(column.dataType())
                            || column.dataType() == Types.DATE
                            || column.dataType() == Types.TIMESTAMP
                            || column.dataType() == Types.TIMESTAMP_WITH_TIMEZONE)) {
                return column;
            }
        }
        throw new SQLException("No writable non-key text or date field is available for the update proof.");
    }

    private static boolean isText(int dataType) {
        return dataType == Types.CHAR
                || dataType == Types.VARCHAR
                || dataType == Types.LONGVARCHAR
                || dataType == Types.NCHAR
                || dataType == Types.NVARCHAR
                || dataType == Types.LONGNVARCHAR;
    }

    private static Object updatedValue(Column column, Object value) throws SQLException {
        if (value instanceof String text) {
            String changed = containsAccentAndApostrophe(text)
                    ? "Atual 'á' " + UUID.randomUUID().toString().substring(0, 8)
                    : "Changed-" + UUID.randomUUID().toString().substring(0, 8);
            if (changed.length() > column.size()) {
                changed = changed.substring(0, column.size());
            }
            return changed;
        }
        if (column.dataType() == Types.DATE) {
            return Date.valueOf(UPDATED_DATE.toLocalDate());
        }
        if (column.dataType() == Types.TIMESTAMP) {
            return Timestamp.valueOf(UPDATED_DATE);
        }
        if (column.dataType() == Types.TIMESTAMP_WITH_TIMEZONE) {
            return Timestamp.valueOf(UPDATED_DATE);
        }
        throw new SQLException("The selected update field is not supported.");
    }

    private static void insertRow(Connection connection, Map<Column, Object> row) throws SQLException {
        List<Column> columns = List.copyOf(row.keySet());
        String names = columns.stream().map(column -> identifier(column.name())).reduce((a, b) -> a + ", " + b).orElseThrow();
        String markers = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));
        String sql = "INSERT INTO " + identifier(TABLE_NAME) + " (" + names + ") VALUES (" + markers + ")";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, columns, row);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("The synthetic row was not inserted.");
            }
        }
    }

    private static boolean findRow(Connection connection, Map<Column, Object> row) throws SQLException {
        List<Column> columns = List.copyOf(row.keySet());
        String where = columns.stream()
                .map(column -> identifier(column.name()) + " = ?")
                .reduce((a, b) -> a + " AND " + b)
                .orElseThrow();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM " + identifier(TABLE_NAME) + " WHERE " + where)) {
            bind(statement, columns, row);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getLong(1) == 1;
            }
        }
    }

    private static void updateRow(
            Connection connection, Map<Column, Object> row, Column updateColumn, Object updatedValue)
            throws SQLException {
        List<Column> whereColumns = List.copyOf(row.keySet());
        String where = whereColumns.stream()
                .map(column -> identifier(column.name()) + " = ?")
                .reduce((a, b) -> a + " AND " + b)
                .orElseThrow();
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE " + identifier(TABLE_NAME) + " SET " + identifier(updateColumn.name()) + " = ? WHERE " + where)) {
            statement.setObject(1, updatedValue);
            bind(statement, whereColumns, row, 2);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("The synthetic row was not updated.");
            }
        }
    }

    private static int deleteRow(Connection connection, Map<Column, Object> row) throws SQLException {
        List<Column> columns = List.copyOf(row.keySet());
        String where = columns.stream()
                .map(column -> identifier(column.name()) + " = ?")
                .reduce((a, b) -> a + " AND " + b)
                .orElseThrow();
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM " + identifier(TABLE_NAME) + " WHERE " + where)) {
            bind(statement, columns, row);
            return statement.executeUpdate();
        }
    }

    private static void bind(PreparedStatement statement, List<Column> columns, Map<Column, Object> values)
            throws SQLException {
        bind(statement, columns, values, 1);
    }

    private static void bind(
            PreparedStatement statement, List<Column> columns, Map<Column, Object> values, int firstIndex)
            throws SQLException {
        for (int i = 0; i < columns.size(); i++) {
            statement.setObject(firstIndex + i, values.get(columns.get(i)));
        }
    }

    private static boolean containsAccentAndApostrophe(String text) {
        return text.indexOf('á') >= 0 && text.indexOf('\'') >= 0;
    }

    private static String identifier(String name) {
        return "[" + name.replace("]", "]]") + "]";
    }

    private record Column(
            String name,
            int ordinal,
            int dataType,
            String typeName,
            int size,
            int nullable,
            boolean autoIncrement,
            boolean generated,
            boolean primaryKey) {
        private String summary() {
            return name + " " + typeName + "(" + size + ")"
                    + (nullable == DatabaseMetaData.columnNoNulls ? " NOT NULL" : " NULL")
                    + (autoIncrement ? " AUTOINCREMENT" : "")
                    + (primaryKey ? " PRIMARY KEY" : "");
        }
    }

    private record Snapshot(long rowCount, byte[] digest) {}

    private record Schema(List<Column> columns, List<String> primaryKeys, List<Index> indexes) {}

    private record Index(String name, boolean nonUnique, String column, short ordinal, String direction) {
        private String summary() {
            return name + ":" + column + (nonUnique ? "" : " UNIQUE");
        }
    }

    public record Result(
            String tableName,
            List<String> columns,
            List<String> indexes,
            long initialRowCount,
            long finalRowCount,
            boolean insertVerified,
            boolean updateVerified,
            boolean deleteVerified,
            boolean reopenVerified,
            boolean schemaUnchanged,
            boolean integrityVerified,
            boolean recordsUnchanged,
            boolean dateRoundTripVerified,
            boolean accentAndApostropheVerified) {}
}
