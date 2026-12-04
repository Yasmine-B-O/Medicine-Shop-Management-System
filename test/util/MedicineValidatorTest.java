package util;

import model.Medicine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MedicineValidatorTest {

    private Medicine valid() {
        return new Medicine("A1", "Aspirin", "Bayer", 50L, 12L, "2030-12-31");
    }

    private boolean hasErrorAbout(List<String> errors, String word) {
        return errors.stream().anyMatch(e -> e.toLowerCase().contains(word.toLowerCase()));
    }

    @Test
    void insert_validMedicineHasNoErrors() {
        assertTrue(MedicineValidator.validateForInsert(valid()).isEmpty());
    }

    @Test
    void insert_requiresIdNameAndCompany() {
        Medicine m = valid();
        m.setUniqueId(" ");
        m.setName(null);
        m.setCompanyName("");
        List<String> errors = MedicineValidator.validateForInsert(m);
        assertTrue(hasErrorAbout(errors, "Medicine ID"));
        assertTrue(hasErrorAbout(errors, "Name"));
        assertTrue(hasErrorAbout(errors, "Company"));
    }

    @Test
    void insert_rejectsNegativeAndMissingNumbers() {
        Medicine m = valid();
        m.setQuantity(-1L);
        m.setPrice(null);
        List<String> errors = MedicineValidator.validateForInsert(m);
        assertTrue(hasErrorAbout(errors, "Quantity"));
        assertTrue(hasErrorAbout(errors, "Price"));
    }

    @Test
    void insert_expiryIsRequired() {
        Medicine m = valid();
        m.setExpDate("");
        assertTrue(hasErrorAbout(MedicineValidator.validateForInsert(m), "Expiry"));
    }

    @Test
    void insert_expiryMustUseYearMonthDay() {
        for (String bad : new String[]{"31-12-2030", "2030/12/31", "abc", "2030-13-01"}) {
            Medicine m = valid();
            m.setExpDate(bad);
            assertTrue(hasErrorAbout(MedicineValidator.validateForInsert(m), "Expiry"), "should be rejected: " + bad);
        }
    }

    @Test
    void insert_expiryMustBeARealDay() {
        Medicine m = valid();
        m.setExpDate("2025-02-30");
        assertTrue(hasErrorAbout(MedicineValidator.validateForInsert(m), "Expiry"),
                "30 February does not exist");
    }
    @Test
    void update_doesNotNeedIdOrExpiry() {
        Medicine m = valid();
        m.setUniqueId(null);
        m.setExpDate(null);
        assertTrue(MedicineValidator.validateForUpdate(m).isEmpty());
    }

    @Test
    void update_rejectsNegativeQuantityAndPrice() {
        Medicine m = valid();
        m.setQuantity(-5L);
        m.setPrice(-1L);
        List<String> errors = MedicineValidator.validateForUpdate(m);
        assertTrue(hasErrorAbout(errors, "Quantity"));
        assertTrue(hasErrorAbout(errors, "Price"));
    }
}
