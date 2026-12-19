package cash.sample.utils;

import java.math.BigDecimal;

public final class MoneyBounds {
    public static final BigDecimal MAX_BD_THRESHOLD = new BigDecimal("999999999999999.9999");
    public static final BigDecimal MIN_BD_THRESHOLD = new BigDecimal("-999999999999999.9999");

    private MoneyBounds() throws UnsupportedOperationException {
      throw new UnsupportedOperationException("MoneyBounds cannot be instantiated.");
    }
}
