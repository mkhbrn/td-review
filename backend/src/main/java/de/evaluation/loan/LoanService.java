package de.evaluation.loan;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class LoanService {
    static final int MAX_INITIAL_DAYS = 14;

    private final LoanRepository repository;
    private final Clock clock;

    LoanService(LoanRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    List<Device> listDevices() {
        return repository.listDevices();
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    Device.Details deviceDetails(long deviceId) {
        Device device = repository.findDevice(deviceId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Das Gerät wurde nicht gefunden."));
        LocalDate today = LocalDate.now(clock);
        List<Loan.View> loans = repository.listLoansForDevice(deviceId).stream().map(loan -> loan.toView(today)).toList();
        LocalDate lastReturnedOn = loans.stream()
                .findFirst()
                .map(Loan.View::returnedOn)
                .orElse(null);
        return new Device.Details(device, loans, lastReturnedOn);
    }

    Device registerDevice(String inventoryCode, String name, String category) {
        return repository.insertDevice(inventoryCode.toUpperCase(Locale.ROOT), name.strip(), category.strip())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Die Inventarnummer ist bereits vergeben."));
    }

    List<Loan.View> listLoans() {
        LocalDate today = LocalDate.now(clock);
        return repository.listLoans().stream()
                .map(loan -> {
                    Loan loanWithDevice = repository.findDevice(loan.deviceId())
                            .map(device -> new Loan(loan.id(), loan.deviceId(), device.inventoryCode(), device.name(),
                                    loan.borrowerName(), loan.borrowedOn(), loan.dueOn(), loan.returnedOn()))
                            .orElse(loan);
                    return loanWithDevice.toView(today);
                })
                .toList();
    }

    List<Loan.View> listLoanPage(int limit, int offset) {
        LocalDate today = LocalDate.now(clock);
        return repository.loanPage(offset, limit).stream().map(loan -> loan.toView(today)).toList();
    }

    Loan.View loanDetails(long loanId) {
        return repository.lookupLoan(loanId).orElseThrow(LoanService::missingLoan).toView(LocalDate.now(clock));
    }

    @Transactional
    Loan.View borrow(long deviceId, String borrowerName, int days) {
        if (!repository.lockDevice(deviceId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Das Gerät wurde nicht gefunden.");
        }
        if (repository.hasOpenLoan(deviceId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Das Gerät ist bereits ausgeliehen.");
        }

        LocalDate today = LocalDate.now(clock);
        LocalDate dueOn = today.plusDays(days - 1L);
        long loanId = repository.insertLoan(deviceId, borrowerName.strip(), today, dueOn);
        return repository.findLoan(loanId).toView(today);
    }

    @Transactional
    Loan.View extend(long loanId, int days) {
        Loan loan = requireUnreturnedLoan(loanId);
        LocalDate today = LocalDate.now(clock);
        if (loan.statusOn(today) == Loan.Status.OVERDUE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Überfällige Ausleihen können nicht verlängert werden.");
        }

        LocalDate dueOn = loan.dueOn().plusDays(days);
        if (dueOn.isAfter(loan.latestDueOn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Eine Ausleihe darf insgesamt höchstens 28 Kalendertage dauern.");
        }

        repository.updateDueDate(loanId, dueOn);
        return repository.findLoan(loanId).toView(today);
    }

    @Transactional
    Loan.View returnLoan(long loanId) {
        requireUnreturnedLoan(loanId);
        LocalDate today = LocalDate.now(clock);
        repository.recordReturn(loanId, today);
        return repository.findLoan(loanId).toView(today);
    }

    List<MonthlySummary> monthlySummary(int months) {
        YearMonth currentMonth = YearMonth.now(clock);
        return repository.monthlySummary(currentMonth.minusMonths(months - 1L).atDay(1), currentMonth.plusMonths(1).atDay(1));
    }

    BigDecimal averagePlannedLoanDays(int months) {
        YearMonth currentMonth = YearMonth.now(clock);
        return repository.averagePlannedLoanDays(currentMonth.minusMonths(months - 1L).atDay(1),
                currentMonth.plusMonths(1).atDay(1));
    }

    private Loan requireUnreturnedLoan(long loanId) {
        Loan loan = repository.lockLoan(loanId).orElseThrow(LoanService::missingLoan);
        if (loan.returnedOn() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Das Gerät wurde bereits zurückgegeben.");
        }
        return loan;
    }

    private static ResponseStatusException missingLoan() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Die Ausleihe wurde nicht gefunden.");
    }
}
