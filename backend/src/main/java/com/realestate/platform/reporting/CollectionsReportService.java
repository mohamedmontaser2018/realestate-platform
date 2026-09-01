package com.realestate.platform.reporting;

import com.realestate.platform.entity.Contract;
import com.realestate.platform.entity.Installment;
import com.realestate.platform.repository.ContractRepository;
import com.realestate.platform.repository.InstallmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Read-only aggregate reporting over the sales/collections lifecycle. Kept
 * intentionally simple (in-memory aggregation over repository reads,
 * appropriate at this data scale) - a real reporting module would push
 * these aggregations into SQL, but the shape (a dedicated reporting
 * service producing summary DTOs, separate from the transactional
 * services) is the point being demonstrated here.
 */
@Service
@RequiredArgsConstructor
public class CollectionsReportService {

    private final ContractRepository contractRepository;
    private final InstallmentRepository installmentRepository;

    @Transactional(readOnly = true)
    public CollectionsSummaryDto collectionsSummary() {
        List<Contract> contracts = contractRepository.findAll();
        BigDecimal totalContracted = contracts.stream()
                .map(Contract::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Installment> installments = installmentRepository.findAll();
        BigDecimal totalCollected = installments.stream()
                .map(Installment::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalOutstanding = installments.stream()
                .map(i -> i.getAmount().subtract(i.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CollectionsSummaryDto(contracts.size(), totalContracted, totalCollected, totalOutstanding);
    }
}
