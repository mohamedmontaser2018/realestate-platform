package com.realestate.platform.integration;

import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.dto.InstallmentDto;
import com.realestate.platform.dto.PaymentDto;
import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Customer;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Centerpiece #2 (part 2): recording a payment must correctly derive
 * installment status (UNPAID -> PARTIALLY_PAID -> PAID) and an overpaying
 * payment must be rejected outright rather than silently producing a
 * negative remaining balance.
 */
class PaymentServiceTest extends AbstractIntegrationTest {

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

    private InstallmentDto.Response createSingleInstallmentOf(String amount) {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal("500000.00"));
        Customer customer = testDataFactory.createCustomer();
        ReservationDto.Response reservation = reservationService.reserveUnit(
                new ReservationDto.Request(customer.getId(), unit.getId(), null, new BigDecimal("1000.00")));
        ContractDto.Request contractReq = new ContractDto.Request(
                "CTR-PAY-" + unit.getId(), reservation.id(), LocalDate.of(2026, 1, 1),
                new BigDecimal(amount), BigDecimal.ZERO, 1, LocalDate.of(2026, 2, 1));
        ContractDto.Response contract = contractService.signContract(contractReq);
        return contract.installments().get(0);
    }

    @Test
    void firstPartialPayment_movesInstallmentToPartiallyPaid() {
        InstallmentDto.Response installment = createSingleInstallmentOf("1000.00");

        PaymentDto.Response payment = paymentService.recordPayment(
                new PaymentDto.Request(installment.id(), new BigDecimal("400.00"), "BANK_TRANSFER", "REF-1"));

        assertThat(payment.amount()).isEqualByComparingTo("400.00");

        var updated = installmentRepository.findById(installment.id()).orElseThrow();
        assertThat(updated.getPaidAmount()).isEqualByComparingTo("400.00");
        assertThat(updated.getStatus()).isEqualTo("PARTIALLY_PAID");
    }

    @Test
    void paymentsSummingToExactAmount_movesInstallmentToPaid() {
        InstallmentDto.Response installment = createSingleInstallmentOf("1000.00");

        paymentService.recordPayment(new PaymentDto.Request(installment.id(), new BigDecimal("600.00"), "CASH", "REF-A"));
        paymentService.recordPayment(new PaymentDto.Request(installment.id(), new BigDecimal("400.00"), "CASH", "REF-B"));

        var updated = installmentRepository.findById(installment.id()).orElseThrow();
        assertThat(updated.getPaidAmount()).isEqualByComparingTo("1000.00");
        assertThat(updated.getStatus()).isEqualTo("PAID");
    }

    @Test
    void paymentExceedingRemainingBalance_isRejectedNotSilentlyOverpaid() {
        InstallmentDto.Response installment = createSingleInstallmentOf("1000.00");

        paymentService.recordPayment(new PaymentDto.Request(installment.id(), new BigDecimal("800.00"), "CASH", "REF-1"));

        assertThatThrownBy(() -> paymentService.recordPayment(
                new PaymentDto.Request(installment.id(), new BigDecimal("300.00"), "CASH", "REF-2")))
                .isInstanceOf(OverpaymentException.class);

        // The rejected payment must NOT have been applied - paid_amount stays exactly where it was.
        var unchanged = installmentRepository.findById(installment.id()).orElseThrow();
        assertThat(unchanged.getPaidAmount()).isEqualByComparingTo("800.00");
        assertThat(unchanged.getStatus()).isEqualTo("PARTIALLY_PAID");
    }

    @Test
    void singlePaymentExceedingFullAmount_isRejectedImmediately() {
        InstallmentDto.Response installment = createSingleInstallmentOf("1000.00");

        assertThatThrownBy(() -> paymentService.recordPayment(
                new PaymentDto.Request(installment.id(), new BigDecimal("1000.01"), "CASH", "REF-1")))
                .isInstanceOf(OverpaymentException.class);

        var unchanged = installmentRepository.findById(installment.id()).orElseThrow();
        assertThat(unchanged.getPaidAmount()).isEqualByComparingTo("0.00");
        assertThat(unchanged.getStatus()).isEqualTo("UNPAID");
    }
}
