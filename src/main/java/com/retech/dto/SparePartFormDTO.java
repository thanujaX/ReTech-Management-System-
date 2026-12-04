package com.retech.dto;

public class SparePartFormDTO {

    private String partName;
    private String category;
    private String compatibleDevice;
    private String unitPrice;
    private String stockQuantity;
    private String reorderLevel;

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCompatibleDevice() { return compatibleDevice; }
    public void setCompatibleDevice(String compatibleDevice) { this.compatibleDevice = compatibleDevice; }

    public String getUnitPrice() { return unitPrice; }
    public void setUnitPrice(String unitPrice) { this.unitPrice = unitPrice; }

    public String getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(String stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(String reorderLevel) { this.reorderLevel = reorderLevel; }
}