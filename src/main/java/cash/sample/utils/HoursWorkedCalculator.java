package cash.sample.utils;

import java.time.Duration;

public final class HoursWorkedCalculator {
    private HoursWorkedCalculator() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("HoursWorkedCalculator cannot be instantiated.");
    }

    public static long calculate(long startShift, long endShift) {
        return Duration.ofMillis(endShift - startShift).toMillis();
    }
}
