package com.realestate.platform.dto;

import com.realestate.platform.validation.ValidContractAmounts;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ContractDto {

    @ValidContractAmounts
    public record Request(
            @NotBlank String contractNumber,
            @NotNull Long reservationId,
            @NotNull LocalDate contractDate,
            @NotNull @Positive BigDecimal totalAmount,
            @NotNull @PositiveOrZero BigDecimal downPayment,
            @NotNull @Min(1) Integer numberOfInstallments,
            @NotNull LocalDate firstInstallmentDueDate
    ) {
    }

    public record Response(
            Long id,
            String contractNumber,
            Long reservationId,
            LocalDate contractDate,
            BigDecimal totalAmount,
            BigDecimal downPayment,
            String status,
            List<InstallmentDto.Response> installments
    ) {
    }
}
