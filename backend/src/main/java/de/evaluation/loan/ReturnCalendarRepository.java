package java.de.evaluation.loan;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class ReturnCalendarRepository {
    private final JdbcTemplate jdbc;

    ReturnCalendarRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<LocalDate> daysWithoutReturns(LocalDate from, LocalDate through) {
        return jdbc.query("""
                SELECT calendar.day::date AS return_free_day
                FROM generate_series(CAST(? AS timestamp), CAST(? AS timestamp), interval '1 day') AS calendar(day)
                WHERE NOT EXISTS (SELECT 1 FROM loan WHERE returned_on = calendar.day::date)
                ORDER BY calendar.day
                """, (row, index) -> row.getObject("return_free_day", LocalDate.class), from, through);
    }
}
