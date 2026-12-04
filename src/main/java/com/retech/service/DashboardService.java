package com.retech.service;

import com.retech.dao.DashboardDAO;
import com.retech.dao.RepairDAO;
import com.retech.dto.DashboardDataDTO;
import com.retech.dto.DashboardStats;
import com.retech.model.RepairStatus;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import com.retech.dto.RecentRepairDTO;

public class DashboardService {

    public static final String[] STATUSES = Arrays.stream(RepairStatus.values())
            .map(RepairStatus::getLabel)
            .toArray(String[]::new);

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final RepairDAO repairDAO = new RepairDAO();

    public DashboardStats getStats() throws SQLException {
        DashboardDataDTO data = dashboardDAO.getDashboardData();
        Map<String, Integer> statusCounts = data.statusCounts();
        int activeRepairs = statusCounts.getOrDefault(RepairStatus.RECEIVED.getLabel(), 0)
                + statusCounts.getOrDefault(RepairStatus.DIAGNOSING.getLabel(), 0)
                + statusCounts.getOrDefault(RepairStatus.IN_PROGRESS.getLabel(), 0);
        int readyForCollection = statusCounts.getOrDefault(RepairStatus.READY_FOR_COLLECTION.getLabel(), 0);
        List<RecentRepairDTO> recentRepairs = repairDAO.findRecent(8);

        return new DashboardStats(data.totalCustomers(), activeRepairs, readyForCollection,
                data.lowStockParts(), data.todayRevenue().doubleValue(), recentRepairs, statusCounts);
    }
}
