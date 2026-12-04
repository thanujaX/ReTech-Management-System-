package com.retech.service;

import com.retech.dao.SparePartDAO;
import com.retech.dto.SparePartFormDTO;
import com.retech.exception.ValidationException;
import com.retech.model.SparePart;
import com.retech.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class SparePartService {

    private static final int MAX_STOCK = 1_000_000;

    private static final int MAX_RESTOCK = 100_000;

    private final SparePartDAO sparePartDAO = new SparePartDAO();


    public List<SparePart> getAllParts() throws SQLException {
        return sparePartDAO.findAll();
    }


    public List<String> getCategories() throws SQLException {
        return sparePartDAO.findCategories();
    }


    public SparePart addPart(SparePartFormDTO form) throws ValidationException, SQLException {

        SparePart part = buildPart(0, form);

        sparePartDAO.insert(part);

        return part;
    }


    public void updatePart(int partId, SparePartFormDTO form) throws ValidationException, SQLException {

        SparePart part = buildPart(partId, form);

        if (!sparePartDAO.update(part)) {
            throw new ValidationException("This spare part no longer exists.");
        }
    }


    public void deletePart(SparePart part) throws ValidationException, SQLException {

        if (sparePartDAO.hasAllocations(part.getPartId())) {
            throw new ValidationException(part.getDisplayId()
                    + " is used in repair records and cannot be deleted. Use Restock to add stock instead.");
        }

        sparePartDAO.delete(part.getPartId());
    }


    public void restock(int partId, String quantityText) throws ValidationException, SQLException {

        int quantity = ValidationUtil.parsePositiveInt(quantityText, "Restock quantity", MAX_RESTOCK);

        if (!sparePartDAO.addStock(partId, quantity)) {
            throw new ValidationException("This spare part no longer exists.");
        }
    }


    private SparePart buildPart(int partId, SparePartFormDTO form) throws ValidationException, SQLException {

        String name = ValidationUtil.requireText(form.getPartName(), "Part name", 100);

        String category = ValidationUtil.optionalText(form.getCategory(), "Category", 100);

        String device = ValidationUtil.optionalText(form.getCompatibleDevice(), "Compatible device", 100);

        SparePart part = new SparePart();

        part.setPartId(partId);
        part.setPartName(name);
        part.setCategory(category);
        part.setCompatibleDevice(device);
        part.setUnitPrice(ValidationUtil.parseMoney(form.getUnitPrice(), "Unit price"));
        part.setStockQuantity(ValidationUtil.parseNonNegativeInt(form.getStockQuantity(), "Stock quantity", MAX_STOCK));
        part.setReorderLevel(ValidationUtil.parseNonNegativeInt(form.getReorderLevel(), "Reorder level", MAX_STOCK));

        if (sparePartDAO.existsByNameAndDevice(name, device, partId)) {
            throw new ValidationException(
                    "A part with this name and compatible device already exists. Use Restock to add stock to it.");
        }

        return part;
    }
}