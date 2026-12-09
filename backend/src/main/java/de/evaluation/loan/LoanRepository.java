package java.de.evaluation.loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
class LoanRepository {
    private static final String DEVICE_SELECT = """
            SELECT d.id, d.inventory_code, d.name, d.category, l.id IS NULL AS available
            FROM device d
            LEFT JOIN loan l ON l.device_id = d.id AND l.returned_on IS NULL
            """;

    private static final String LOAN_SELECT = """
            SELECT l.id, l.device_id, d.inventory_code, d.name AS device_name,
                   l.borrower_name, l.borrowed_on, l.due_on, l.returned_on
            FROM loan l
            JOIN device d ON d.id = l.device_id
            """;

    private static final String LOAN_ORDER = "ORDER BY l.borrowed_on DESC, l.id DESC";

    private static final RowMapper<Loan> MAP_LOAN = (row, index) -> new Loan(
            row.getLong("id"), row.getLong("device_id"), row.getString("inventory_code"),
            row.getString("device_name"), row.getString("borrower_name"),
            row.getObject("borrowed_on", LocalDate.class), row.getObject("due_on", LocalDate.class),
            row.getObject("returned_on", LocalDate.class));

    private static final RowMapper<Device> MAP_DEVICE = (row, index) -> new Device(row.getLong("id"),
            row.getString("inventory_code"), row.getString("name"), row.getString("category"), row.getBoolean("available"));

    private final JdbcTemplate jdbc;

    LoanRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<Device> listDevices() {
        return jdbc.query(DEVICE_SELECT + "ORDER BY d.name, d.inventory_code", MAP_DEVICE);
    }

    Optional<Device> findDevice(long deviceId) {
        return jdbc.query(DEVICE_SELECT + "WHERE d.id = ?", MAP_DEVICE, deviceId).stream().findFirst();
    }

    Optional<Device> insertDevice(String inventoryCode, String name, String category) {
        return jdbc.query("""
                INSERT INTO device (inventory_code, name, category)
                VALUES (?, ?, ?)
                ON CONFLICT (inventory_code) DO NOTHING
                RETURNING id, inventory_code, name, category, true AS available
                """, MAP_DEVICE, inventoryCode, name, category).stream().findFirst();
    }

    List<Loan> listLoans() {
        return jdbc.query(LOAN_SELECT + LOAN_ORDER, MAP_LOAN);
    }

    List<Loan> loanPage(int offset, int limit) {
        return jdbc.query(LOAN_SELECT + LOAN_ORDER + " LIMIT ? OFFSET ?", MAP_LOAN, limit, offset);
    }

    List<Loan> listLoansForDevice(long deviceId) {
        return jdbc.query(LOAN_SELECT + "WHERE l.device_id = ? " + LOAN_ORDER, MAP_LOAN, deviceId);
    }

    long countCompletedLoans(long deviceId) {
        return jdbc.queryForObject("""
                SELECT count(*) FROM loan WHERE device_id = ? AND returned_on IS NOT NULL
                """, Long.class, deviceId);
    }

    boolean lockDevice(long deviceId) {
        return !jdbc.queryForList("SELECT id FROM device WHERE id = ? FOR UPDATE", Long.class, deviceId).isEmpty();
    }

    boolean hasOpenLoan(long deviceId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM loan WHERE device_id = ? AND returned_on IS NULL)
                """, Boolean.class, deviceId));
    }

    long insertLoan(long deviceId, String borrowerName, LocalDate borrowedOn, LocalDate dueOn) {
        return jdbc.queryForObject("""
                INSERT INTO loan (device_id, borrower_name, borrowed_on, due_on)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """, Long.class, deviceId, borrowerName, borrowedOn, dueOn);
    }

    Optional<Loan> lockLoan(long loanId) {
        return jdbc.query(LOAN_SELECT + "WHERE l.id = ? FOR UPDATE OF l", MAP_LOAN, loanId).stream().findFirst();
    }

    Loan findLoan(long loanId) {
        return lookupLoan(loanId).orElseThrow();
    }

    Optional<Loan> lookupLoan(long loanId) {
        return jdbc.query(LOAN_SELECT + "WHERE l.id = ?", MAP_LOAN, loanId).stream().findFirst();
    }

    void updateDueDate(long loanId, LocalDate dueOn) {
        jdbc.update("UPDATE loan SET due_on = ? WHERE id = ?", dueOn, loanId);
    }

    void recordReturn(long loanId, LocalDate returnedOn) {
        jdbc.update("CALL record_loan_return(?, ?)", loanId, returnedOn);
    }

    List<MonthlySummary> monthlySummary(LocalDate from, LocalDate until) {
        return jdbc.query("""
                SELECT month_start, loan_count, returned_count, late_return_count
                FROM loan_monthly_summary(?, ?)
                ORDER BY month_start
                """, (row, index) -> new MonthlySummary(row.getObject("month_start", LocalDate.class),
                row.getLong("loan_count"), row.getLong("returned_count"), row.getLong("late_return_count")),
                from, until);
    }

    BigDecimal averagePlannedLoanDays(LocalDate from, LocalDate until) {
        return jdbc.queryForObject("SELECT average_planned_loan_days(?, ?)", BigDecimal.class, from, until);
    }
}
