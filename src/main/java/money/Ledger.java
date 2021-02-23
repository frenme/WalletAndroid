package money;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Ledger implements AutoCloseable {
    private final Connection connection;

    private Ledger(Connection connection) {
        this.connection = connection;
    }

    public static Ledger open(String path) throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("sqlite driver missing");
        }
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        Statement statement = connection.createStatement();
        statement.execute("CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "kind TEXT NOT NULL,"
                + "amount_cents INTEGER NOT NULL,"
                + "tx_date TEXT NOT NULL,"
                + "category TEXT NOT NULL,"
                + "note TEXT NOT NULL)");
        statement.close();
        return new Ledger(connection);
    }

    public void close() throws SQLException {
        connection.close();
    }
}
