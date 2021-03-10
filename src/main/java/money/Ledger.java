package money;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
        Ledger ledger = new Ledger(connection);
        ledger.init();
        return ledger;
    }

    private void init() throws SQLException {
        Statement statement = connection.createStatement();
        statement.execute("CREATE TABLE IF NOT EXISTS transactions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "kind TEXT NOT NULL,"
                + "amount_cents INTEGER NOT NULL,"
                + "tx_date TEXT NOT NULL,"
                + "category TEXT NOT NULL,"
                + "note TEXT NOT NULL)");
        statement.close();
    }

    public Transaction add(String kind, String amount, String date, String category, String note) throws SQLException {
        String cleanKind = Money.parseKind(kind);
        long cents = Money.parseCents(amount);
        String cleanDate = Money.parseDate(date);
        if (category == null || category.trim().length() == 0) {
            throw new IllegalArgumentException("bad category");
        }
        String cleanCategory = category.trim();
        String cleanNote = note == null ? "" : note.trim();
        PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO transactions (kind, amount_cents, tx_date, category, note) VALUES (?, ?, ?, ?, ?)");
        try {
            statement.setString(1, cleanKind);
            statement.setLong(2, cents);
            statement.setString(3, cleanDate);
            statement.setString(4, cleanCategory);
            statement.setString(5, cleanNote);
            statement.executeUpdate();
        } finally {
            statement.close();
        }
        Statement query = connection.createStatement();
        ResultSet keys = query.executeQuery("SELECT last_insert_rowid()");
        keys.next();
        long id = keys.getLong(1);
        keys.close();
        query.close();
        return new Transaction(id, cleanKind, cents, cleanDate, cleanCategory, cleanNote);
    }

    public List<Transaction> list() throws SQLException {
        return filter(null, null);
    }

    public List<Transaction> filter(String month, String category) throws SQLException {
        String sql = "SELECT id, kind, amount_cents, tx_date, category, note FROM transactions WHERE 1 = 1";
        List<String> params = new ArrayList<String>();
        if (month != null) {
            sql += " AND tx_date LIKE ?";
            params.add(Money.parseMonth(month) + "%");
        }
        if (category != null && category.trim().length() > 0) {
            sql += " AND category = ?";
            params.add(category.trim());
        }
        sql += " ORDER BY tx_date, id";
        PreparedStatement statement = connection.prepareStatement(sql);
        try {
            for (int i = 0; i < params.size(); i++) {
                statement.setString(i + 1, params.get(i));
            }
            ResultSet rows = statement.executeQuery();
            List<Transaction> found = new ArrayList<Transaction>();
            while (rows.next()) {
                found.add(new Transaction(
                        rows.getLong("id"),
                        rows.getString("kind"),
                        rows.getLong("amount_cents"),
                        rows.getString("tx_date"),
                        rows.getString("category"),
                        rows.getString("note")));
            }
            rows.close();
            return found;
        } finally {
            statement.close();
        }
    }

    public Report report(String month) throws SQLException {
        List<Transaction> rows = filter(month, null);
        return build(rows);
    }

    private Report build(List<Transaction> rows) {
        long inCents = 0;
        long outCents = 0;
        Map<String, Long> byCategory = new LinkedHashMap<String, Long>();
        for (int i = 0; i < rows.size(); i++) {
            Transaction row = rows.get(i);
            if ("in".equals(row.kind)) {
                inCents += row.cents;
            } else {
                outCents += row.cents;
                Long current = byCategory.get(row.category);
                if (current == null) {
                    current = Long.valueOf(0);
                }
                byCategory.put(row.category, Long.valueOf(current.longValue() + row.cents));
            }
        }
        return new Report(inCents, outCents, byCategory);
    }

    public void delete(long id) throws SQLException {
        PreparedStatement statement = connection.prepareStatement("DELETE FROM transactions WHERE id = ?");
        try {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("missing row");
            }
        } finally {
            statement.close();
        }
    }

    public String largestExpense(String month) throws SQLException {
        Report report = report(month);
        String best = "";
        long max = -1L;
        for (String category : report.outByCategory.keySet()) {
            long value = report.outByCategory.get(category).longValue();
            if (value > max) {
                max = value;
                best = category;
            }
        }
        return best;
    }

    public void close() throws SQLException {
        connection.close();
    }
}
