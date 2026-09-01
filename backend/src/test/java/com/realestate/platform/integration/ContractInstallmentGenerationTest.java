package com.realestate.platform.integration;

import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.dto.InstallmentDto;
import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Customer;
import com.realestate.platform.entity.Unit;
import com.realestate.platform.service.ContractService;
import com.realestate.platform.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Centerpiece #2 (part 1): the installment schedule generated when a
 * contract is signed must sum EXACTLY back to (total_amount - down_payment)
 * - checked with BigDecimal.compareTo/isEqualByComparingTo (exact), never
 * an approximate delta comparison. Covers cases that divide evenly and
 * cases that do not.
 */
class ContractInstallmentGenerationTest extends AbstractIntegrationTest {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ContractService contractService;
    @Autowired
    private TestDataFactory testDataFactory;

    @ParameterizedTest
    @CsvSource({
            "500000.00, 50000.00, 12",   // divides evenly
            "500000.00, 50000.00, 7",    // does NOT divide evenly
            "333333.33, 33333.33, 6",    // odd cents, does not divide evenly
            "1000000.00, 0.00, 36",      // zero down payment
            "250000.01, 0.01, 5",        // remainder cascades
            "199999.99, 99999.99, 1"     // single installment
    })
    void installmentSchedule_sumsExactlyToRemainingBalance(
            String totalAmount, String downPayment, int numberOfInstallments) {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal(totalAmount));
        Customer customer = testDataFactory.createCustomer();

        ReservationDto.Response reservation = reservationService.reserveUnit(
                new ReservationDto.Request(customer.getId(), unit.getId(), null, new BigDecimal("5000.00")));

        ContractDto.Request req = new ContractDto.Request(
                "CTR-" + unit.getId() + "-" + numberOfInstallments,
                reservation.id(),
                LocalDate.of(2026, 1, 1),
                new BigDecimal(totalAmount),
                new BigDecimal(downPayment),
                numberOfInstallments,
                LocalDate.of(2026, 2, 1));

        ContractDto.Response contract = contractService.signContract(req);

        assertThat(contract.installments()).hasSize(numberOfInstallments);

        BigDecimal expectedRemaining = new BigDecimal(totalAmount).subtract(new BigDecimal(downPayment));
        BigDecimal sum = contract.installments().stream()
                .map(InstallmentDto.Response::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Exact equality, not "close enough".
        assertThat(sum).isEqualByComparingTo(expectedRemaining);

        // installment_number sequence and due dates are correct.
        for (int i = 0; i < numberOfInstallments; i++) {
            InstallmentDto.Response installment = contract.installments().get(i);
            assertThat(installment.installmentNumber()).isEqualTo(i + 1);
            assertThat(installment.dueDate()).isEqualTo(LocalDate.of(2026, 2, 1).plusMonths(i));
            assertThat(installment.paidAmount()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(installment.status()).isEqualTo("UNPAID");
        }
    }

    @Test
    void nonEvenSplit_onlyLastInstallmentDiffersFromTheRest() {
        Unit unit = testDataFactory.createAvailableUnit(new BigDecimal("100000.00"));
        Customer customer = testDataFactory.createCustomer();
        ReservationDto.Response reservation = reservationService.reserveUnit(
                new ReservationDto.Request(customer.getId(), unit.getId(), null, new BigDecimal("1000.00")));

        ContractDto.Request req = new ContractDto.Request(
                "CTR-NONEVEN-1", reservation.id(), LocalDate.of(2026, 1, 1),
                new BigDecimal("100000.00"), BigDecimal.ZERO, 3, LocalDate.of(2026, 2, 1));

        ContractDto.Response contract = contractService.signContract(req);
        List<InstallmentDto.Response> installments = contract.installments();

        assertThat(installments.get(0).amount()).isEqualByComparingTo("33333.33");
        assertThat(installments.get(1).amount()).isEqualByComparingTo("33333.33");
        assertThat(installments.get(2).amount()).isEqualByComparingTo("33333.34");

        BigDecimal sum = installments.stream().map(InstallmentDto.Response::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(sum).isEqualByComparingTo("100000.00");
    }
}
