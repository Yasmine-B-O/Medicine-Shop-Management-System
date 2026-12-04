package dao;

import model.Role;
import model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserDAOTest {

    private final UserDAO dao = new UserDAO();
    private final List<String> createdUsernames = new ArrayList<>();

    @BeforeAll
    static void requireTestDatabase() {
        String url = System.getenv("DB_URL");
        Assumptions.assumeTrue(url != null && url.toLowerCase().contains("test"),
                "Set DB_URL to a *test* database (its name must contain 'test') to run the DAO tests");
    }

    @AfterEach
    void cleanUp() throws SQLException {
        for (String username : createdUsernames) {
            Optional<User> found = dao.findByUsername(username);
            if (found.isPresent()) dao.deleteById(found.get().getAppuserId());
        }
        createdUsernames.clear();
    }

    private User newUser(String role) {
        String username = "test_" + UUID.randomUUID().toString().substring(0, 8);
        createdUsernames.add(username);
        return new User(role, "Test User", "01-01-2000", "0612345678",
                "test@example.com", username, "not-a-real-hash", "Test address");
    }

    @Test
    void insertThenFindReturnsTheSameData() throws SQLException {
        User u = newUser(Role.PHARMACIST);
        dao.insert(u);

        Optional<User> found = dao.findByUsername(u.getUsername());
        assertTrue(found.isPresent());
        assertEquals("Test User", found.get().getName());
        assertEquals(Role.PHARMACIST, found.get().getUserRole());
        assertEquals("01-01-2000", found.get().getDob());
        assertEquals("test@example.com", found.get().getEmail());
        assertEquals("Test address", found.get().getAddress());
    }

    @Test
    void insertFillsInTheGeneratedId() throws SQLException {
        User u = newUser(Role.ADMIN);
        dao.insert(u);
        assertNotNull(u.getAppuserId());
        assertTrue(u.getAppuserId() > 0);
    }

    @Test
    void findByUsername_unknownUserIsEmpty() throws SQLException {
        assertFalse(dao.findByUsername("nobody_" + UUID.randomUUID()).isPresent());
    }

    @Test
    void usernameExists() throws SQLException {
        User u = newUser(Role.PHARMACIST);
        assertFalse(dao.usernameExists(u.getUsername()));
        dao.insert(u);
        assertTrue(dao.usernameExists(u.getUsername()));
    }

    @Test
    void duplicateUsernameIsRejectedByTheDatabase() throws SQLException {
        User first = newUser(Role.PHARMACIST);
        dao.insert(first);
        User second = newUser(Role.PHARMACIST);
        second.setUsername(first.getUsername());
        assertThrows(SQLException.class, () -> dao.insert(second));
    }

    @Test
    void sqlInjectionInUsernameIsJustAnUnknownName() throws SQLException {
        assertFalse(dao.findByUsername("' OR '1'='1").isPresent());
    }

    @Test
    void updateChangesRoleAndProfileFields() throws SQLException {
        User u = newUser(Role.PHARMACIST);
        dao.insert(u);

        u.setUserRole(Role.ADMIN);
        u.setName("Changed Name");
        u.setAddress("New address");
        u.setDob("02-02-1990");
        assertTrue(dao.update(u));

        User reloaded = dao.findByUsername(u.getUsername()).get();
        assertEquals(Role.ADMIN, reloaded.getUserRole());
        assertEquals("Changed Name", reloaded.getName());
        assertEquals("New address", reloaded.getAddress());
        assertEquals("02-02-1990", reloaded.getDob());
    }

    @Test
    void updateOfAnUnknownUserReturnsFalse() throws SQLException {
        User ghost = newUser(Role.PHARMACIST);   // never inserted
        assertFalse(dao.update(ghost));
    }

    @Test
    void deleteByIdRemovesTheUser() throws SQLException {
        User u = newUser(Role.PHARMACIST);
        dao.insert(u);
        assertTrue(dao.deleteById(u.getAppuserId()));
        assertFalse(dao.usernameExists(u.getUsername()));
    }

    @Test
    void deleteOfAnUnknownIdReturnsFalse() throws SQLException {
        assertFalse(dao.deleteById(Integer.MAX_VALUE));
    }

    @Test
    void findAllContainsAnInsertedUser() throws SQLException {
        User u = newUser(Role.PHARMACIST);
        dao.insert(u);
        assertTrue(dao.findAll().contains(u));      // User.equals compares usernames
    }
}
