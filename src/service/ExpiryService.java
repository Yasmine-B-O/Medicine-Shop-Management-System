package service;

import model.Medicine;
import util.DateUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class ExpiryService {

    public static final int EXPIRY_WARNING_DAYS = 30;
    public static final long LOW_STOCK_THRESHOLD = 10;

    private ExpiryService() { }

    public static List<Medicine> expired(List<Medicine> all, LocalDate today) {
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : all) {
            LocalDate d = DateUtil.parseExpiry(m.getExpDate());
            if (d != null && d.isBefore(today)) result.add(m);
        }
        return result;
    }

    public static List<Medicine> expiringSoon(List<Medicine> all, LocalDate today, int days) {
        LocalDate limit = today.plusDays(days);
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : all) {
            LocalDate d = DateUtil.parseExpiry(m.getExpDate());
            if (d != null && !d.isBefore(today) && !d.isAfter(limit)) result.add(m);
        }
        return result;
    }

    public static List<Medicine> lowStock(List<Medicine> all, long threshold) {
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : all) {
            if (m.getQuantity() != null && m.getQuantity() < threshold) result.add(m);
        }
        return result;
    }

    public static List<Medicine> invalidExpiry(List<Medicine> all) {
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : all) {
            if (DateUtil.parseExpiry(m.getExpDate()) == null) result.add(m);
        }
        return result;
    }
}

