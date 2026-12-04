
package com.retech.model;

import java.math.BigDecimal;

public class PartsAllocation {

    private int allocationId;
    private int repairId;
    private int partId;
    private int quantity;
    private BigDecimal unitPrice = BigDecimal.ZERO;

    public PartsAllocation() {
    }

    public int getAllocationId() {
        return allocationId;
    }

    public void setAllocationId(int allocationId) {
        this.allocationId = allocationId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public int getPartId() {
        return partId;
    }

    public void setPartId(int partId) {
        this.partId = partId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice != null
                ? unitPrice
                : BigDecimal.ZERO;
    }
}
