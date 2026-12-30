package dpanhan.desktop.report;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface ReportConnectionProvider {
    Connection open() throws SQLException;
}
