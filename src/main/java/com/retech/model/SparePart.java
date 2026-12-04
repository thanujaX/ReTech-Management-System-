package com.retech.model;

import java.math.BigDecimal;

public class SparePart {

    private int partId;
    private String partName;
    private String category;
    private String compatibleDevice;
    private BigDecimal unitPrice = BigDecimal.ZERO;
    private int stockQuantity;
    private int reorderLevel;

    public SparePart() {}

    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCompatibleDevice() { return compatibleDevice; }
    public void setCompatibleDevice(String compatibleDevice) { this.compatibleDevice = compatibleDevice; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public String getDisplayId() {
        return String.format("PRT-%04d", partId);
    }

    public boolean isLowStock() {
        return stockQuantity <= reorderLevel;
    }

    public String getStockStatus() {
        return isLowStock() ? "Low Stock" : "In Stock";
    }

    @Override
    public String toString() {
        return getDisplayId() + " - " + partName;
    }
}