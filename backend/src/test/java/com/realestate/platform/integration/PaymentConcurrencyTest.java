package com.realestate.platform.integration;

import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.dto.InstallmentDto;
import com.realestate.platform.dto.PaymentDto;
import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Customer;
import com.realestate.platform.entity.Installment;
import com.realestate.platform.entity.Unit;
import com.realestate.platform.exception.OverpaymentException;
import com.realestate.platform.repository.InstallmentRepository;
import com.realestate.platform.service.ContractService;
import com.realestate.platform.service.PaymentService;
import com.realestate.platform.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Centerpiece #2 (part 3): two simultaneous payment requests race against
 * the same installment where, together, they would overpay it. At most one
 * may succeed - guarded by InstallmentRepository#tryApplyPayment, the same
 * "UPDATE ... WHERE" family as the unit-reservation guard. This is a real
 * concurrent race against the real database, not a sequential simulation.
 */
class PaymentConcurrencyTest extends AbstractIntegrationTest {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ContractService contractService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private InstallmentRepository installmentRepository;
    @Autowired
    private TestDataFactory testDataFactory;

    @Test
    void twoConcurrentPaymentsThatTogetherWouldOverpay_atMostOneSucceeds() throws Exception {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal("500000.00"));
        Customer customer = testDataFactory.createCustomer();
        ReservationDto.Response reservation = reservationService.reserveUnit(
                new ReservationDto.Request(customer.getId(), unit.getId(), null, new BigDecimal("1000.00")));
        ContractDto.Response contract = contractService.signContract(new ContractDto.Request(
                "CTR-RACE-" + unit.getId(), reservation.id(), LocalDate.of(2026, 1, 1),
                new BigDecimal("1000.00"), BigDecimal.ZERO, 1, LocalDate.of(2026, 2, 1)));
        InstallmentDto.Response installment = contract.installments().get(0); // amount = 1000.00

        // Each payment is 700.00; together (1400.00) they would overpay a 1000.00 installment.
        // Individually, either one alone is valid.
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<PayResult> resultA = pool.submit(() -> attemptPay(installment.id(), "700.00", "RACE-A", ready, go));
            Future<PayResult> resultB = pool.submit(() -> attemptPay(installment.id(), "700.00", "RACE-B", ready, go));

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            PayResult a = resultA.get(10, TimeUnit.SECONDS);
            PayResult b = resultB.get(10, TimeUnit.SECONDS);

            long successes = List.of(a, b).stream().filter(r -> r.success).count();
            assertThat(successes).as("at most one of two overpaying-together payments may succeed").isEqualTo(1);

            PayResult rejected = a.success ? b : a;
            assertThat(rejected.exception).isInstanceOf(OverpaymentException.class);

            Installment finalState = installmentRepository.findById(installment.id()).orElseThrow();
            // Exactly the one successful 700.00 payment applied - never both, never a negative remainder.
            assertThat(finalState.getPaidAmount()).isEqualByComparingTo("700.00");
            assertThat(finalState.getStatus()).isEqualTo("PARTIALLY_PAID");
            assertThat(finalState.getAmount().subtract(finalState.getPaidAmount()))
                    .as("remaining balance must never go negative")
                    .isGreaterThanOrEqualTo(BigDecimal.ZERO);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void twoConcurrentPaymentsThatTogetherExactlyFillInstallment_bothSucceed() throws Exception {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal("500000.00"));
        Customer customer = testDataFactory.createCustomer();
        ReservationDto.Response reservation = reservationService.reserveUnit(
                new ReservationDto.Request(customer.getId(), unit.getId(), null, new BigDecimal("1000.00")));
        ContractDto.Response contract = contractService.signContract(new ContractDto.Request(
                "CTR-RACE2-" + unit.getId(), reservation.id(), LocalDate.of(2026, 1, 1),
                new BigDecimal("1000.00"), BigDecimal.ZERO, 1, LocalDate.of(2026, 2, 1)));
        InstallmentDto.Response installment = contract.installments().get(0); // amount = 1000.00

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<PayResult> resultA = pool.submit(() -> attemptPay(installment.id(), "500.00", "SPLIT-A", ready, go));
            Future<PayResult> resultB = pool.submit(() -> attemptPay(installment.id(), "500.00", "SPLIT-B", ready, go));

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            PayResult a = resultA.get(10, TimeUnit.SECONDS);
            PayResult b = resultB.get(10, TimeUnit.SECONDS);

            assertThat(a.success).isTrue();
            assertThat(b.success).isTrue();

            Installment finalState = installmentRepository.findById(installment.id()).orElseThrow();
            assertThat(finalState.getPaidAmount()).isEqualByComparingTo("1000.00");
            assertThat(finalState.getStatus()).isEqualTo("PAID");
        } finally {
            pool.shutdownNow();
        }
    }

    private PayResult attemptPay(Long installmentId, String amount, String ref, CountDownLatch ready, CountDownLatch go) {
        try {
            ready.countDown();
            go.await();
            PaymentDto.Response response = paymentService.recordPayment(
                    new PaymentDto.Request(installmentId, new BigDecimal(amount), "CASH", ref));
            return new PayResult(true, response, null);
        } catch (Exception e) {
            return new PayResult(false, null, e);
        }
    }

    private record PayResult(boolean success, PaymentDto.Response response, Exception exception) {
    }
}
