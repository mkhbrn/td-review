package java.de.evaluation.loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ReturnCalendarController {
    private final ReturnCalendarRepository repository;

    ReturnCalendarController(ReturnCalendarRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/reports/return-free-days")
    List<LocalDate> returnFreeDays(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate through) {
        if (from.getYear() < 1 || through.getYear() > 9999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bitte gib Datumswerte im Format JJJJ-MM-TT an.");
        }
        if (from.isAfter(through) || ChronoUnit.DAYS.between(from, through) >= 366) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Der Zeitraum muss 1 bis 366 Kalendertage umfassen.");
        }
        return repository.daysWithoutReturns(from, through);
    }
}
