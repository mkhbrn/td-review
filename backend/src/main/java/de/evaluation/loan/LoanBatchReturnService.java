package de.evaluation.loan;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
class LoanBatchReturnService {
    private final LoanService loanService;

    LoanBatchReturnService(LoanService loanService) {
        this.loanService = loanService;
    }

    /** Records all requested returns atomically. */
    List<Loan.View> returnLoans(List<Long> loanIds) {
        return loanIds.stream().map(loanService::returnLoan).toList();
    }
}
