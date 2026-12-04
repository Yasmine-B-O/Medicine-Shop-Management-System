package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void correctPasswordVerifies() {
        String stored = PasswordHasher.hash("ChangeMe123!");
        assertTrue(PasswordHasher.verify("ChangeMe123!", stored));
    }

    @Test
    void wrongPasswordIsRejected() {
        String stored = PasswordHasher.hash("ChangeMe123!");
        assertFalse(PasswordHasher.verify("changeme123!", stored));
        assertFalse(PasswordHasher.verify("", stored));
    }

    @Test
    void storedValueIsNeverThePlainPassword() {
        String stored = PasswordHasher.hash("secret");
        assertNotEquals("secret", stored);
        assertFalse(stored.contains("secret"));
    }

    @Test
    void samePasswordGivesDifferentHashes_becauseOfTheSalt() {
        assertNotEquals(PasswordHasher.hash("secret"), PasswordHasher.hash("secret"));
    }

    @Test
    void storedFormatIsIterationsSaltHash_andFitsTheColumn() {
        String stored = PasswordHasher.hash("secret");
        String[] parts = stored.split(":");
        assertEquals(3, parts.length);
        assertTrue(Integer.parseInt(parts[0]) >= 100_000, "iteration count too low");
        assertTrue(stored.length() <= 255, "must fit VARCHAR(255)");
    }

    @Test
    void verifyNeverThrows_onMalformedInput() {
        assertFalse(PasswordHasher.verify("x", null));
        assertFalse(PasswordHasher.verify(null, "120000:aaaa:bbbb"));
        assertFalse(PasswordHasher.verify("x", "admin"));            // an old plain-text password
        assertFalse(PasswordHasher.verify("x", "1:@@:@@"));          // not valid Base64
        assertFalse(PasswordHasher.verify("x", "abc:def:ghi"));      // iterations not a number
    }

    @Test
    void hashingNullIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
