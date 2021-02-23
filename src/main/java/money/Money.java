package money;

import java.text.ParseException;
import java.text.SimpleDateFormat;

public final class Money {
    private Money() {
    }

    public static long parseCents(String text) {
        if (text == null) {
            throw new IllegalArgumentException("bad amount");
        }
        String value = text.trim();
        if (!value.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("bad amount");
        }
        String[] parts = value.split("\\.");
        long dollars = Long.parseLong(parts[0]);
        long fraction = 0;
        if (parts.length == 2) {
            String digits = parts[1];
            if (digits.length() == 1) {
                digits = digits + "0";
            }
            fraction = Long.parseLong(digits);
        }
        if (dollars > 100000000L) {
            throw new IllegalArgumentException("bad amount");
        }
        long total = dollars * 100 + fraction;
        if (total <= 0) {
            throw new IllegalArgumentException("bad amount");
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
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        try {
            format.parse(text);
        } catch (ParseException ex) {
            throw new IllegalArgumentException("bad date");
        }
        return text;
    }

    public static String parseMonth(String text) {
        if (text == null || !text.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException("bad month");
        }
        parseDate(text + "-01");
        return text;
    }

    public static String parseKind(String text) {
        if ("in".equals(text) || "out".equals(text)) {
            return text;
        }
        throw new IllegalArgumentException("bad kind");
    }
}
