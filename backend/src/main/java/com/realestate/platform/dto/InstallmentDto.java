package com.realestate.platform.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InstallmentDto {

    public record Response(
            Long id,
            Long contractId,
            Integer installmentNumber,
            LocalDate dueDate,
            BigDecimal amount,
            BigDecimal paidAmount,
            String status
    ) {
    }
}
