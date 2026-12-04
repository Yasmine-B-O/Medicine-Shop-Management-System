package util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DateUtilTest {


    @Test
    void parseExpiry_validDate() {
        assertEquals(LocalDate.of(2030, 12, 31), DateUtil.parseExpiry("2030-12-31"));
    }

    @Test
    void parseExpiry_ignoresSurroundingSpaces() {
        assertEquals(LocalDate.of(2030, 1, 5), DateUtil.parseExpiry("  2030-01-05 "));
    }

    @Test
    void parseExpiry_nullOrBlankGivesNull() {
        assertNull(DateUtil.parseExpiry(null));
        assertNull(DateUtil.parseExpiry(""));
        assertNull(DateUtil.parseExpiry("   "));
    }

    @Test
    void parseExpiry_wrongFormatGivesNull() {
        assertNull(DateUtil.parseExpiry("31-12-2030"));
        assertNull(DateUtil.parseExpiry("2030/12/31"));
        assertNull(DateUtil.parseExpiry("2030-1-5"));
        assertNull(DateUtil.parseExpiry("abc"));
    }

    @Test
    void parseExpiry_impossibleMonthGivesNull() {
        assertNull(DateUtil.parseExpiry("2025-13-01"));
        assertNull(DateUtil.parseExpiry("2025-00-10"));
    }

    @Test
    void parseExpiry_impossibleDayGivesNull() {
        assertNull(DateUtil.parseExpiry("2025-02-30"), "30 February must be rejected, not turned into 28 February");
        assertNull(DateUtil.parseExpiry("2025-02-31"));
        assertNull(DateUtil.parseExpiry("2025-04-31"));
    }

    @Test
    void parseExpiry_leapDayOnlyInLeapYears() {
        assertEquals(LocalDate.of(2024, 2, 29), DateUtil.parseExpiry("2024-02-29"));
        assertNull(DateUtil.parseExpiry("2023-02-29"));
    }


    @Test
    void parseDob_validDate() {
        assertEquals(LocalDate.of(2000, 12, 31), DateUtil.parseDob("31-12-2000"));
    }

    @Test
    void parseDob_wrongOrderGivesNull() {
        assertNull(DateUtil.parseDob("2000-12-31"));
    }

    @Test
    void parseDob_impossibleDayGivesNull() {
        assertNull(DateUtil.parseDob("30-02-2000"));
    }
}
