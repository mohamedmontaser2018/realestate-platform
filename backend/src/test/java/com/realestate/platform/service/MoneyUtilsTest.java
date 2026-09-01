package com.realestate.platform.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exact-cents precision tests for the installment-schedule split algorithm.
 * Every assertion checks an EXACT sum, never an approximate/delta comparison,
 * because money must never be handled as floating point.
 */
class MoneyUtilsTest {

    @Test
    void toCents_and_fromCents_roundTripExactly() {
        assertThat(MoneyUtils.toCents(new BigDecimal("1234.56"))).isEqualTo(123456L);
        assertThat(MoneyUtils.fromCents(123456L)).isEqualByComparingTo("1234.56");
        assertThat(MoneyUtils.toCents(new BigDecimal("0.01"))).isEqualTo(1L);
        assertThat(MoneyUtils.toCents(new BigDecimal("0.00"))).isEqualTo(0L);
    }

    @Test
    void splitEvenly_exactDivision_allInstallmentsEqual() {
        // 1000.00 across 4 installments divides exactly: 250.00 each.
        List<Long> parts = MoneyUtils.splitEvenly(100_000L, 4);
        assertThat(parts).containsExactly(25_000L, 25_000L, 25_000L, 25_000L);
        assertThat(parts.stream().mapToLong(Long::longValue).sum()).isEqualTo(100_000L);
    }

    @Test
    void splitEvenly_nonEvenDivision_lastInstallmentAbsorbsRemainder() {
        // 1000.00 across 3 installments: 333.33 + 333.33 + 333.34 = 1000.00 exactly.
        List<Long> parts = MoneyUtils.splitEvenly(100_000L, 3);
        assertThat(parts).containsExactly(33_333L, 33_333L, 33_334L);
        assertThat(parts.stream().mapToLong(Long::longValue).sum()).isEqualTo(100_000L);
    }

    @Test
    void splitEvenly_oneCentRemainderAcrossManyInstallments() {
        // 100.01 across 10: base 10, remainder 1 cent -> last gets it.
        List<Long> parts = MoneyUtils.splitEvenly(10_001L, 10);
        assertThat(parts).hasSize(10);
        for (int i = 0; i < 9; i++) {
            assertThat(parts.get(i)).isEqualTo(1000L);
        }
        assertThat(parts.get(9)).isEqualTo(1001L);
        assertThat(parts.stream().mapToLong(Long::longValue).sum()).isEqualTo(10_001L);
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 3",
            "100000, 6",
            "100000, 7",
            "999999, 11",
            "1, 3",
            "2, 3",
            "1234567, 13",
            "50000, 1",
            "0, 5"
    })
    void splitEvenly_alwaysSumsExactlyToInput(long totalCents, int count) {
        List<Long> parts = MoneyUtils.splitEvenly(totalCents, count);
        assertThat(parts).hasSize(count);
        long sum = parts.stream().mapToLong(Long::longValue).sum();
        assertThat(sum).isEqualTo(totalCents);
        assertThat(parts).allMatch(p -> p >= 0);
    }

    @Test
    void splitEvenly_rejectsNonPositiveCount() {
        assertThatThrownBy(() -> MoneyUtils.splitEvenly(1000L, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MoneyUtils.splitEvenly(1000L, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void splitEvenly_rejectsNegativeTotal() {
        assertThatThrownBy(() -> MoneyUtils.splitEvenly(-100L, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
