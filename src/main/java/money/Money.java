package money;

public final class Money {
    private Money() {
    }

    public static long parseCents(String text) {
        if (text == null) {
            throw new IllegalArgumentException("bad amount");
        }
        String value = text.trim();
        if (!value.matches("-?\\d+(\\.\\d+)?")) {
            throw new IllegalArgumentException("bad amount");
        }
        boolean negative = value.startsWith("-");
        if (negative) {
            value = value.substring(1);
        }
        String[] parts = value.split("\\.");
        long dollars = Long.parseLong(parts[0]);
        long cents = 0;
        if (parts.length == 2) {
            cents = Long.parseLong(parts[1]);
        }
        long total = dollars * 100 + cents;
        if (negative) {
            total = -total;
        }
        return total;
    }

    public static String format(long cents) {
        long abs = Math.abs(cents);
        String body = (abs / 100) + "." + String.format("%02d", abs % 100);
        if (cents < 0) {
            return "-" + body;
        }
        return body;
    }

    public static String parseDate(String text) {
        if (text == null || !text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("bad date");
        }
        return text;
    }
}
