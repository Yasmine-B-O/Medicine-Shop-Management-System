package util;

import model.User;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserValidatorTest {

    private User validUser() {
        return new User("Pharmacist", "Salma Alami", "15-03-1999", "0612345678",
                "salma.alami@mail.com", "salma", "secret123", "12 Rue des Fleurs");
    }

    private boolean hasErrorAbout(List<String> errors, String word) {
        return errors.stream().anyMatch(e -> e.toLowerCase().contains(word.toLowerCase()));
    }


    @Test
    void insert_validUserHasNoErrors() {
        assertTrue(UserValidator.validateForInsert(validUser()).isEmpty());
    }

    @Test
    void insert_reportsEachMissingField() {
        User u = new User();
        List<String> errors = UserValidator.validateForInsert(u);
        for (String field : new String[]{"Name", "Date of Birth", "Mobile", "Email", "Username", "Password", "Address", "Role"}) {
            assertTrue(hasErrorAbout(errors, field), "expected an error about: " + field);
        }
    }

    @Test
    void insert_blankSpacesCountAsMissing() {
        User u = validUser();
        u.setName("   ");
        assertTrue(hasErrorAbout(UserValidator.validateForInsert(u), "Name"));
    }

    @Test
    void insert_dobMustBeARealDate() {
        for (String bad : new String[]{"not-a-date", "32-01-2000", "2000-01-31", "30-02-2000"}) {
            User u = validUser();
            u.setDob(bad);
            assertFalse(UserValidator.validateForInsert(u).isEmpty(), "DOB should be rejected: " + bad);
        }
    }


    @Test
    void mobile_mustBeExactlyTenDigits() {
        assertTrue(UserValidator.isValidMobile("0612345678"));
        assertFalse(UserValidator.isValidMobile("061234567"));
        assertFalse(UserValidator.isValidMobile("06123456789"));
        assertFalse(UserValidator.isValidMobile("06123abc78"));
        assertFalse(UserValidator.isValidMobile(""));
        assertFalse(UserValidator.isValidMobile(null));
    }


    @Test
    void email_commonValidAddressesAreAccepted() {
        for (String ok : new String[]{"john.doe@mail.com", "a@b.co.ma", "first_last+tag@example.org", "x@y.io"}) {
            assertTrue(UserValidator.isValidEmail(ok), "should be valid: " + ok);
        }
    }

    @Test
    void email_obviousGarbageIsRejected() {
        for (String bad : new String[]{null, "", "abc", "a@b", "a@@b.com", "a b@c.com", "a@b.c", "@mail.com"}) {
            assertFalse(UserValidator.isValidEmail(bad), "should be invalid: " + bad);
        }
    }

    @Test
    void email_consecutiveDotsAreRejected() {
        assertFalse(UserValidator.isValidEmail("a@b..com"));
        assertFalse(UserValidator.isValidEmail("..@x.com"));
    }

    // ---------- profile update ----------

    @Test
    void profileUpdate_doesNotRequirePasswordOrUsername() {
        User u = validUser();
        u.setPassword(null);
        u.setUsername(null);
        assertTrue(UserValidator.validateForProfileUpdate(u).isEmpty());
    }

    @Test
    void profileUpdate_rejectsBadMobileAndEmail() {
        User u = validUser();
        u.setMobileNumber("123");
        u.setEmail("nope");
        List<String> errors = UserValidator.validateForProfileUpdate(u);
        assertTrue(hasErrorAbout(errors, "Mobile"));
        assertTrue(hasErrorAbout(errors, "Email"));
    }

    @Test
    void isAllDigits() {
        assertTrue(UserValidator.isAllDigits("12345"));
        assertFalse(UserValidator.isAllDigits("12a45"));
        assertFalse(UserValidator.isAllDigits(""));
        assertFalse(UserValidator.isAllDigits(null));
    }
}
