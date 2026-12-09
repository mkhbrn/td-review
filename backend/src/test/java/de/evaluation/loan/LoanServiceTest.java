package java.de.evaluation.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 5, 15);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-05-14T22:30:00Z"), ZoneId.of("Europe/Berlin"));

    @Mock
    LoanRepository repository;

    @Test
    void firstDayCountsTowardsLoanDuration() {
        var service = new LoanService(repository, CLOCK);
        LocalDate dueDate = TODAY.plusDays(13);
        when(repository.lockDevice(2)).thenReturn(true);
        when(repository.insertLoan(2, "Team Test", TODAY, dueDate)).thenReturn(1L);
        when(repository.findLoan(1)).thenReturn(loan(TODAY, dueDate, null));

        Loan.View response = service.borrow(2, " Team Test ", 14);

        assertThat(response.borrowedOn()).isEqualTo(TODAY);
        assertThat(response.dueOn()).isEqualTo(dueDate);
    }

    @Test
    void returningOnDueDateIsOnTime() {
        var service = new LoanService(repository, CLOCK);
        when(repository.lockLoan(1)).thenReturn(Optional.of(loan(TODAY.minusDays(7), TODAY, null)));
        when(repository.findLoan(1)).thenReturn(loan(TODAY.minusDays(7), TODAY, TODAY));

        Loan.View response = service.returnLoan(1);

        verify(repository).recordReturn(1, TODAY);
        assertThat(response.status()).isEqualTo(Loan.Status.RETURNED);
        assertThat(response.returnedLate()).isFalse();
    }

    @Test
    void extensionStartsAtExistingDueDate() {
        var service = new LoanService(repository, CLOCK);
        LocalDate oldDueDate = TODAY.plusDays(3);
        LocalDate newDueDate = oldDueDate.plusDays(2);
        when(repository.lockLoan(1)).thenReturn(Optional.of(loan(TODAY.minusDays(4), oldDueDate, null)));
        when(repository.findLoan(1)).thenReturn(loan(TODAY.minusDays(4), newDueDate, null));

        assertThat(service.extend(1, 2).dueOn()).isEqualTo(newDueDate);
        verify(repository).updateDueDate(1, newDueDate);
    }

    @Test
    void rejectsExtensionBeyondMaximumTotalDuration() {
        var service = new LoanService(repository, CLOCK);
        when(repository.lockLoan(1)).thenReturn(Optional.of(loan(TODAY.minusDays(26), TODAY, null)));

        assertThatThrownBy(() -> service.extend(1, 2))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("höchstens 28 Kalendertage");
        verify(repository).lockLoan(1);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void showsTheRemainingExtensionDaysForAnOpenLoan() {
        assertThat(loan(TODAY.minusDays(25), TODAY, null).toView(TODAY).extensionDaysAvailable()).isEqualTo(2);
        assertThat(loan(TODAY.minusDays(27), TODAY, null).toView(TODAY).extensionDaysAvailable()).isZero();
        assertThat(loan(TODAY.minusDays(7), TODAY.minusDays(1), null).toView(TODAY).extensionDaysAvailable()).isZero();
        assertThat(loan(TODAY.minusDays(7), TODAY, TODAY).toView(TODAY).extensionDaysAvailable()).isZero();
    }

    @Test
    void monthlyReportIncludesTheCurrentMonthAcrossTheYearBoundary() {
        new LoanService(repository, CLOCK).monthlySummary(12);

        verify(repository).monthlySummary(LocalDate.of(2025, 6, 1), LocalDate.of(2026, 6, 1));
    }

    private static Loan loan(LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        return new Loan(1, 2, "NB-02", "Notebook", "Team Test", borrowedOn, dueOn, returnedOn);
    }
}
