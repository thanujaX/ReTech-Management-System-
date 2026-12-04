package com.retech.service;

import com.retech.dao.RepairHistoryDAO;
import com.retech.dto.RepairHistoryDTO;

import java.sql.SQLException;
import java.util.List;

public class RepairHistoryService {

    private final RepairHistoryDAO repairHistoryDAO = new RepairHistoryDAO();

    public List<RepairHistoryDTO> getHistory() throws SQLException {
        return repairHistoryDAO.findHistory();
    }
}
