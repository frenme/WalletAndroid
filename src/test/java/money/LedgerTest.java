package money;

import org.junit.Test;

import java.io.File;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class LedgerTest {
    @Test
    public void parsesMoneyAndDate() {
        assertEquals(1250L, Money.parseCents("12.5"));
        assertEquals(1200L, Money.parseCents("12"));
        assertEquals("12.50", Money.format(1250));
        try {
            Money.parseCents("-1");
            fail("negative");
        } catch (IllegalArgumentException ex) {
            assertEquals("bad amount", ex.getMessage());
        }
        try {
            Money.parseCents("1.234");
            fail("fraction");
        } catch (IllegalArgumentException ex) {
            assertEquals("bad amount", ex.getMessage());
        }
        try {
            Money.parseDate("2019-02-31");
            fail("date");
        } catch (IllegalArgumentException ex) {
            assertEquals("bad date", ex.getMessage());
        }
    }

    @Test
    public void storesAndFilters() throws Exception {
        File file = File.createTempFile("finance", ".db");
        file.delete();
        Ledger ledger = Ledger.open(file.getAbsolutePath());
        try {
            ledger.add("in", "100.00", "2021-02-21", "salary", "february");
            ledger.add("out", "12.50", "2021-02-22", "food", "lunch");
            ledger.add("out", "4.00", "2021-03-01", "food", "snack");
            List<Transaction> february = ledger.filter("2021-02", null);
            assertEquals(2, february.size());
            Report report = ledger.report("2021-02");
            assertEquals(10000L, report.inCents);
            assertEquals(1250L, report.outCents);
            assertEquals(8750L, report.balance());
            assertEquals(Long.valueOf(1250L), report.outByCategory.get("food"));
            Report empty = ledger.report("2020-01");
            assertEquals(0L, empty.inCents);
            assertEquals(0L, empty.outCents);
            assertEquals(0L, empty.balance());
            assertEquals("food", ledger.largestExpense("2021-02"));
            ledger.delete(february.get(1).id);
            assertEquals(1, ledger.filter("2021-02", null).size());
            try {
                ledger.delete(9999L);
                fail("missing");
            } catch (IllegalArgumentException ex) {
                assertEquals("missing row", ex.getMessage());
            }
        } finally {
            ledger.close();
            file.delete();
        }
    }
}
