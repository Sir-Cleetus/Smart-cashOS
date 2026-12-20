package cash.sample.utils;

import java.time.Duration;

public final class HoursWorkedCalculator {
    private HoursWorkedCalculator() {
        throw new UnsupportedOperationException("HoursWorkedCalculator cannot be instantiated.");
    }

    public static long calculate(long startShift, long endShift) {
        Duration duration = Duration.ofMillis(endShift);
        duration.minusMillis(startShift);

        duration.dividedBy(1000);
        duration.dividedBy(60);
        duration.dividedBy(60);
        return duration.toMillis();
    }
}
