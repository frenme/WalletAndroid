package money;

public final class Transaction {
    public final long id;
    public final String kind;
    public final long cents;
    public final String date;
    public final String category;
    public final String note;

    public Transaction(long id, String kind, long cents, String date, String category, String note) {
        this.id = id;
        this.kind = kind;
        this.cents = cents;
        this.date = date;
        this.category = category;
        this.note = note;
    }
}
