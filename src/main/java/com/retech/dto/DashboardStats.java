package com.retech.dto;

import java.util.List;
import java.util.Map;


public class DashboardStats {

    private final int totalCustomers;
    private final int activeRepairs;
    private final int readyForCollection;
    private final int lowStockParts;
    private final double todayRevenue;
    private final List<RecentRepairDTO> recentRepairs;
    private final Map<String, Integer> statusCounts;

    public DashboardStats(int totalCustomers, int activeRepairs, int readyForCollection,
                          int lowStockParts, double todayRevenue,
                          List<RecentRepairDTO> recentRepairs,
                          Map<String, Integer> statusCounts) {
        this.totalCustomers = totalCustomers;
        this.activeRepairs = activeRepairs;
        this.readyForCollection = readyForCollection;
        this.lowStockParts = lowStockParts;
        this.todayRevenue = todayRevenue;
        this.recentRepairs = recentRepairs;
        this.statusCounts = statusCounts;
    }

    public int getTotalCustomers() { return totalCustomers; }
    public int getActiveRepairs() { return activeRepairs; }
    public int getReadyForCollection() { return readyForCollection; }
    public int getLowStockParts() { return lowStockParts; }
    public double getTodayRevenue() { return todayRevenue; }
    public List<RecentRepairDTO> getRecentRepairs() { return recentRepairs; }
    public Map<String, Integer> getStatusCounts() { return statusCounts; }
}
