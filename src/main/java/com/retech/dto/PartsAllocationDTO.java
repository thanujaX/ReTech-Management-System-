
package com.retech.dto;

import java.math.BigDecimal;

public class PartsAllocationDTO {

    private final int allocationId;
    private final int repairId;
    private final int partId;
    private final String partName;
    private final int quantity;
    private final BigDecimal unitPrice;

    public PartsAllocationDTO(
            int allocationId,
            int repairId,
            int partId,
            String partName,
            int quantity,
            BigDecimal unitPrice) {

        this.allocationId = allocationId;
        this.repairId = repairId;
        this.partId = partId;
        this.partName = partName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getAllocationId() {
        return allocationId;
    }

    public int getRepairId() {
        return repairId;
    }

    public int getPartId() {
        return partId;
    }

    public String getPartCode() {
        return String.format("PRT-%04d", partId);
    }

    public String getPartName() {
        return partName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
