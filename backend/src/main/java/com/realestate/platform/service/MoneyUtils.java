package com.realestate.platform.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Money is never handled as floating point anywhere in this codebase.
 * Database columns are NUMERIC(14,2) (exact) and Java entity fields are
 * BigDecimal, but every arithmetic operation that matters for correctness
 * (installment-schedule generation, payment application, overpayment
 * checks) is done in integer cents (a plain {@code long}) via the helpers
 * below, then converted back to BigDecimal(scale=2) only for storage.
 *
 * Remainder policy for schedule generation: when (total - down payment)
 * does not divide evenly across N installments, every installment gets the
 * floor amount and the LAST installment absorbs the remaining cents. This
 * keeps all but the final installment identical (easier for customers to
 * plan around) and guarantees the sum equals the remaining balance exactly.
 */
public final class MoneyUtils {

    private MoneyUtils() {
    }

    /** Converts an exact-scale-2 BigDecimal amount to integer cents. */
    public static long toCents(BigDecimal amount) {
        if (amount == null) {
            return 0L;
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY).unscaledValue().longValueExact();
    }

    /** Converts integer cents back to a scale-2 BigDecimal amount. */
    public static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }

    /**
     * Splits {@code totalCents} into {@code count} installment amounts
     * (in cents) such that every element is >= 0 and the elements sum
     * EXACTLY to {@code totalCents}. The last element absorbs the
     * remainder when the division is not exact.
     */
    public static List<Long> splitEvenly(long totalCents, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Installment count must be positive");
        }
        if (totalCents < 0) {
            throw new IllegalArgumentException("Total to split must not be negative");
        }
        long base = totalCents / count;
        long remainder = totalCents % count;
        List<Long> result = new ArrayList<>(count);
        for (int i = 0; i < count - 1; i++) {
            result.add(base);
        }
        result.add(base + remainder);
        return result;
    }
}
