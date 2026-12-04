package com.retech.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RepairHistoryDTO(String repairId, String customerName, String device, String technician,
                               LocalDate receivedDate, String status, BigDecimal invoiceTotal,
                               String invoiceNumber) {
}
