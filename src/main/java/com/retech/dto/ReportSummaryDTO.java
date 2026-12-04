package com.retech.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ReportSummaryDTO(BigDecimal totalRevenue, BigDecimal todayRevenue, int paidInvoices,
                               int lowStockParts, Map<String, Integer> statusCounts) {
}
