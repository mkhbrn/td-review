package java.de.evaluation.loan;

import java.time.LocalDate;
import java.util.List;

record Device(long id, String inventoryCode, String name, String category, boolean available) {
    record Details(Device device, List<Loan.View> loans, LocalDate lastReturnedOn) {
    }
}
