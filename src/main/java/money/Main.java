package money;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        String path = "data/finance.db";
        try {
            Ledger ledger = Ledger.open(path);
            try {
                if (args.length == 0) {
                    menu(ledger);
                } else {
                    command(ledger, args);
                }
            } finally {
                ledger.close();
            }
        } catch (Exception ex) {
            System.out.println("error: " + ex.getMessage());
            System.exit(1);
        }
    }

    static void command(Ledger ledger, String[] args) throws SQLException {
        if ("add".equals(args[0])) {
            if (args.length < 5) {
                throw new IllegalArgumentException("usage: add <in|out> <amount> <date> <category> [note]");
            }
            String note = args.length > 5 ? args[5] : "";
            Transaction row = ledger.add(args[1], args[2], args[3], args[4], note);
            System.out.println("saved " + row.id);
        } else if ("list".equals(args[0])) {
            printRows(ledger.list());
        } else if ("filter".equals(args[0])) {
            String month = args.length > 1 ? args[1] : null;
            String category = args.length > 2 ? args[2] : null;
            printRows(ledger.filter(month, category));
        } else if ("report".equals(args[0])) {
            String month = args.length > 1 ? args[1] : null;
            printReport(ledger.report(month));
        } else if ("delete".equals(args[0])) {
            if (args.length < 2) {
                throw new IllegalArgumentException("usage: delete <id>");
            }
            long id;
            try {
                id = Long.parseLong(args[1]);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("missing row");
            }
            ledger.delete(id);
            System.out.println("deleted " + args[1]);
        } else if ("top".equals(args[0])) {
            String month = args.length > 1 ? args[1] : null;
            String category = ledger.largestExpense(month);
            System.out.println(category.length() == 0 ? "none" : category);
        } else {
            throw new IllegalArgumentException("unknown command");
        }
    }

    private static void menu(Ledger ledger) throws SQLException {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("1 add  2 list  3 filter  4 report  5 quit  6 delete  7 top");
        while (scanner.hasNextLine()) {
            String choice = scanner.nextLine().trim();
            if ("5".equals(choice) || "quit".equals(choice)) {
                return;
            }
            if ("1".equals(choice)) {
                System.out.println("kind amount date category note");
                String line = scanner.nextLine();
                String[] parts = line.split(" ", 5);
                if (parts.length < 4) {
                    System.out.println("error: bad amount");
                    continue;
                }
                String note = parts.length > 4 ? parts[4] : "";
                Transaction row = ledger.add(parts[0], parts[1], parts[2], parts[3], note);
                System.out.println("saved " + row.id);
            } else if ("2".equals(choice)) {
                printRows(ledger.list());
            } else if ("3".equals(choice)) {
                System.out.println("month category");
                String line = scanner.nextLine().trim();
                String[] parts = line.split(" ", 2);
                String month = parts.length > 0 && parts[0].length() > 0 ? parts[0] : null;
                String category = parts.length > 1 ? parts[1] : null;
                printRows(ledger.filter(month, category));
            } else if ("4".equals(choice)) {
                System.out.println("month or blank");
                String month = scanner.nextLine().trim();
                printReport(ledger.report(month.length() == 0 ? null : month));
            } else if ("6".equals(choice)) {
                System.out.println("id");
                ledger.delete(Long.parseLong(scanner.nextLine().trim()));
                System.out.println("deleted");
            } else if ("7".equals(choice)) {
                System.out.println("month or blank");
                String month = scanner.nextLine().trim();
                String category = ledger.largestExpense(month.length() == 0 ? null : month);
                System.out.println(category.length() == 0 ? "none" : category);
            } else {
                System.out.println("error: unknown command");
            }
            System.out.println("1 add  2 list  3 filter  4 report  5 quit  6 delete  7 top");
        }
    }

    private static void printRows(List<Transaction> rows) {
        if (rows.isEmpty()) {
            System.out.println("no rows");
            return;
        }
        for (int i = 0; i < rows.size(); i++) {
            Transaction row = rows.get(i);
            System.out.println(row.id + " " + row.kind + " " + Money.format(row.cents)
                    + " " + row.date + " " + row.category + " " + row.note);
        }
    }

    private static void printReport(Report report) {
        System.out.println("in " + Money.format(report.inCents));
        System.out.println("out " + Money.format(report.outCents));
        System.out.println("balance " + Money.format(report.balance()));
        for (String category : report.outByCategory.keySet()) {
            System.out.println(category + " " + Money.format(report.outByCategory.get(category).longValue()));
        }
    }
}
