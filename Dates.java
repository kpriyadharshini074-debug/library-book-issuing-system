package library.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public final class Dates {
    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    private Dates() {
    }

    public static String format(Date date) {
        if (date == null) {
            return "-";
        }
        synchronized (FORMAT) {
            return FORMAT.format(date);
        }
    }

    public static java.sql.Date toSqlDate(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }
        synchronized (FORMAT) {
            return java.sql.Date.valueOf(FORMAT.format(date));
        }
    }

    public static String displayStatus(String status, java.sql.Date dueDate) {
        if ("Issued".equals(status) && dueDate != null) {
            java.sql.Date today = toSqlDate(new Date());
            if (dueDate.before(today)) {
                return "Overdue";
            }
        }
        return status;
    }
}
