package com.realestate.platform.integration;

import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Customer;
import com.realestate.platform.entity.Unit;
import com.realestate.platform.entity.UnitStatus;
import com.realestate.platform.exception.UnitNotAvailableException;
import com.realestate.platform.repository.UnitRepository;
import com.realestate.platform.service.ReservationService;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Centerpiece #1: fires TWO truly concurrent reservation attempts at the
 * same unit and asserts exactly one wins. Both threads block on a
 * CountDownLatch so they submit their guarded UPDATE as close together as
 * physically possible, then race against the real Postgres database - this
 * is not a simulated race, it is the actual concurrency primitive
 * (UnitRepository#tryReserve) under actual concurrent load.
 */
class ReservationConcurrencyTest extends AbstractIntegrationTest {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private UnitRepository unitRepository;
    @Autowired
    private TestDataFactory testDataFactory;

    @Test
    void twoConcurrentReservationsOnSameUnit_exactlyOneWins() throws Exception {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal("500000.00"));
        Customer customerA = testDataFactory.createCustomer();
        Customer customerB = testDataFactory.createCustomer();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        try {
            Future<Result> resultA = pool.submit(() -> attemptReserve(unit.getId(), customerA.getId(), ready, go));
            Future<Result> resultB = pool.submit(() -> attemptReserve(unit.getId(), customerB.getId(), ready, go));

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            Result a = resultA.get(10, TimeUnit.SECONDS);
            Result b = resultB.get(10, TimeUnit.SECONDS);

            long successes = List.of(a, b).stream().filter(r -> r.success).count();
            long rejections = List.of(a, b).stream().filter(r -> !r.success).count();

            assertThat(successes).as("exactly one concurrent reservation attempt should win").isEqualTo(1);
            assertThat(rejections).isEqualTo(1);

            Result rejected = a.success ? b : a;
            assertThat(rejected.exception).isInstanceOf(UnitNotAvailableException.class);

            Unit finalState = unitRepository.findById(unit.getId()).orElseThrow();
            assertThat(finalState.getStatus()).isEqualTo(UnitStatus.RESERVED);
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Higher-load variant: N=8 threads race for a single unit. Still exactly
     * one must win, no matter how many concurrent contenders there are.
     */
    @RepeatedTest(2)
    void manyConcurrentReservationsOnSameUnit_exactlyOneWins() throws Exception {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal("750000.00"));
        int contenders = 8;
        List<Customer> customers = IntStream.range(0, contenders)
                .mapToObj(i -> testDataFactory.createCustomer())
                .toList();

        CountDownLatch ready = new CountDownLatch(contenders);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(contenders);
        try {
            List<Future<Result>> futures = customers.stream()
                    .map(c -> pool.submit(() -> attemptReserve(unit.getId(), c.getId(), ready, go)))
                    .toList();

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            AtomicInteger successCount = new AtomicInteger();
            for (Future<Result> f : futures) {
                Result r = f.get(10, TimeUnit.SECONDS);
                if (r.success) {
                    successCount.incrementAndGet();
                } else {
                    assertThat(r.exception).isInstanceOf(UnitNotAvailableException.class);
                }
            }
            assertThat(successCount.get()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    private Result attemptReserve(Long unitId, Long customerId, CountDownLatch ready, CountDownLatch go) {
        try {
            ready.countDown();
            go.await();
            ReservationDto.Response response = reservationService.reserveUnit(
                    new ReservationDto.Request(customerId, unitId, null, new BigDecimal("10000.00")));
            return new Result(true, response, null);
        } catch (Exception e) {
            return new Result(false, null, e);
        }
    }

    private record Result(boolean success, ReservationDto.Response response, Exception exception) {
    }
}
