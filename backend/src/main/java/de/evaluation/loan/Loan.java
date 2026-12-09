package java.de.evaluation.loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

record Loan(long id, long deviceId, String inventoryCode, String deviceName, String borrowerName,
            LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
    static final int MAX_EXTENSION_DAYS = 7;
    private static final int MAX_TOTAL_DAYS = 28;

    enum Status { OPEN, OVERDUE, RETURNED }

    Status statusOn(LocalDate today) {
        if (returnedOn != null) {
            return Status.RETURNED;
        }
        return today.isAfter(dueOn) ? Status.OVERDUE : Status.OPEN;
    }

    View toView(LocalDate today) {
        Status status = statusOn(today);
        int extensionDaysAvailable = status == Status.OPEN
                ? (int) Math.min(MAX_EXTENSION_DAYS, ChronoUnit.DAYS.between(dueOn, latestDueOn()))
                : 0;
        return new View(id, deviceId, inventoryCode, deviceName, borrowerName, borrowedOn, dueOn,
                returnedOn, status, returnedOn != null && returnedOn.isAfter(dueOn), extensionDaysAvailable);
    }

    LocalDate latestDueOn() {
        return borrowedOn.plusDays(MAX_TOTAL_DAYS - 1L);
    }

    record View(long id, long deviceId, String inventoryCode, String deviceName, String borrowerName,
                LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn, Status status,
                boolean returnedLate, int extensionDaysAvailable) {
    }
}
