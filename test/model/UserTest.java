package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User user(String username, String password) {
        return new User(Role.PHARMACIST, "Name", "01-01-2000", "0612345678",
                "a@b.com", username, password, "Address");
    }

    @Test
    void constructorKeepsAllFields() {
        User u = user("bob", "pw");
        assertEquals(Role.PHARMACIST, u.getUserRole());
        assertEquals("Name", u.getName());
        assertEquals("01-01-2000", u.getDob());
        assertEquals("0612345678", u.getMobileNumber());
        assertEquals("a@b.com", u.getEmail());
        assertEquals("bob", u.getUsername());
        assertEquals("pw", u.getPassword());
        assertEquals("Address", u.getAddress());
    }

    @Test
    void toStringNeverShowsThePassword() {
        assertFalse(user("bob", "topsecret").toString().contains("topsecret"));
    }

    @Test
    void twoUsersWithTheSameUsernameAreEqual() {
        assertEquals(user("bob", "one"), user("bob", "two"));
        assertEquals(user("bob", "one").hashCode(), user("bob", "two").hashCode());
    }

    @Test
    void differentUsernamesAreNotEqual() {
        assertNotEquals(user("bob", "pw"), user("alice", "pw"));
    }

    @Test
    void roleNamesMatchTheValuesStoredInTheDatabase() {
        assertEquals("Admin", Role.ADMIN);
        assertEquals("Pharmacist", Role.PHARMACIST);
    }
}
