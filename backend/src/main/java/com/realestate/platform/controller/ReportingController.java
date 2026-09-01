package com.realestate.platform.controller;

import com.realestate.platform.reporting.CollectionsReportService;
import com.realestate.platform.reporting.CollectionsSummaryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** No business logic here - delegates to CollectionsReportService. */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportingController {

    private final CollectionsReportService reportService;

    @GetMapping("/collections-summary")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    public CollectionsSummaryDto collectionsSummary() {
        return reportService.collectionsSummary();
    }
}
