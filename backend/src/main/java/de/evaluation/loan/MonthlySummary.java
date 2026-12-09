package de.evaluation.loan;

import java.time.LocalDate;

record MonthlySummary(LocalDate monthStart, long loanCount, long returnedCount, long lateReturnCount) {
}
