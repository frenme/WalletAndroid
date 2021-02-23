package money;

import java.util.Collections;
import java.util.Map;

public final class Report {
    public final long inCents;
    public final long outCents;
    public final Map<String, Long> outByCategory;

    public Report(long inCents, long outCents, Map<String, Long> outByCategory) {
        this.inCents = inCents;
        this.outCents = outCents;
        this.outByCategory = Collections.unmodifiableMap(outByCategory);
    }

    public long balance() {
        return inCents - outCents;
    }
}
