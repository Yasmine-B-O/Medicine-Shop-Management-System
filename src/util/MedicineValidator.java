package util;

import model.Medicine;
import java.util.ArrayList;
import java.util.List;

public final class MedicineValidator {

    private MedicineValidator() { }

    public static List<String> validateForInsert(Medicine m) {
        List<String> errors = new ArrayList<>();

        if (isBlank(m.getUniqueId())) errors.add("Medicine ID is required.");
        if (isBlank(m.getName())) errors.add("Name is required.");
        if (isBlank(m.getCompanyName())) errors.add("Company Name is required.");

        if (m.getQuantity() == null || m.getQuantity() < 0) {
            errors.add("Quantity must be a valid positive number.");
        }

        if (m.getPrice() == null || m.getPrice() < 0) {
            errors.add("Price must be a valid positive number.");
        }

        if (isBlank(m.getExpDate())) {
            errors.add("Expiry Date is required.");
        } else if (DateUtil.parseExpiry(m.getExpDate()) == null) {
            errors.add("Expiry Date must be in yyyy-MM-dd format (e.g., 2025-12-31).");
        }

        return errors;
    }

    public static List<String> validateForUpdate(Medicine m) {
        List<String> errors = new ArrayList<>();

        if (isBlank(m.getName())) errors.add("Name is required.");
        if (isBlank(m.getCompanyName())) errors.add("Company Name is required.");

        if (m.getQuantity() == null || m.getQuantity() < 0) {
            errors.add("Total Quantity must be valid.");
        }

        if (m.getPrice() == null || m.getPrice() < 0) {
            errors.add("Price must be valid.");
        }

        return errors;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}