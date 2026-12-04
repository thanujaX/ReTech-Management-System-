package com.retech.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardDataDTO(int totalCustomers, int lowStockParts, BigDecimal todayRevenue,
                               Map<String, Integer> statusCounts) {
}
