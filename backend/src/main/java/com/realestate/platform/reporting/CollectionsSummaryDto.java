package com.realestate.platform.reporting;

import java.math.BigDecimal;

public record CollectionsSummaryDto(
        long activeContracts,
        BigDecimal totalContractedAmount,
        BigDecimal totalCollected,
        BigDecimal totalOutstanding
) {
}
