package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {

    public static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() { }

    public static LocalDate parseDob(String s) {
        return tryParse(s, DMY);
    }

    public static LocalDate parseExpiry(String s) {
        return tryParse(s, YMD);
    }

    private static LocalDate tryParse(String s, DateTimeFormatter fmt) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s.trim(), fmt); }
        catch (DateTimeParseException e) { return null; }
    }
}
