package com.retech.service;

import com.retech.dao.ReportDAO;
import com.retech.dto.ReportSummaryDTO;

import java.sql.SQLException;

public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();

    public ReportSummaryDTO getSummary() throws SQLException {
        return reportDAO.getSummary();
    }
}
