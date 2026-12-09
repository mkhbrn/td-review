package de.evaluation.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class LoanController {
    private final LoanService service;
    private final LoanBatchReturnService batchReturnService;

    LoanController(LoanService service, LoanBatchReturnService batchReturnService) {
        this.service = service;
        this.batchReturnService = batchReturnService;
    }

    @GetMapping("/devices")
    List<Device> listDevices() {
        return service.listDevices();
    }

    @GetMapping("/devices/{id}")
    Device.Details deviceDetails(@PathVariable long id) {
        return service.deviceDetails(id);
    }

    @PostMapping("/devices")
    ResponseEntity<Device> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        Device device = service.registerDevice(request.inventoryCode(), request.name(), request.category());
        return ResponseEntity.created(URI.create("/api/devices/" + device.id())).body(device);
    }

    @GetMapping("/loans")
    List<Loan.View> listLoans() {
        return service.listLoans();
    }

    @GetMapping("/loans/page")
    List<Loan.View> loanPage(@RequestParam(defaultValue = "0") @Min(0) int offset,
                            @RequestParam(defaultValue = "25") @Min(1) @Max(100) int limit) {
        return service.listLoanPage(offset, limit);
    }

    @GetMapping("/loans/{id}")
    Loan.View loanDetails(@PathVariable long id) {
        return service.loanDetails(id);
    }

    @PostMapping("/loans")
    @ResponseStatus(HttpStatus.CREATED)
    Loan.View borrow(@Valid @RequestBody BorrowRequest request) {
        return service.borrow(request.deviceId(), request.borrowerName(), request.days());
    }

    @PostMapping("/loans/{id}/extend")
    Loan.View extend(@PathVariable long id, @Valid @RequestBody ExtendRequest request) {
        return service.extend(id, request.days());
    }

    @PostMapping("/loans/{id}/return")
    Loan.View returnLoan(@PathVariable long id) {
        return service.returnLoan(id);
    }

    @PostMapping("/loans/returns")
    List<Loan.View> returnLoans(@Valid @RequestBody BatchReturnRequest request) {
        return batchReturnService.returnLoans(request.loanIds());
    }

    @GetMapping("/reports/monthly")
    List<MonthlySummary> monthlySummary(@RequestParam @Min(1) @Max(24) int months) {
        return service.monthlySummary(months);
    }

    @GetMapping("/reports/planned-duration")
    PlannedDuration plannedDuration(@RequestParam(defaultValue = "6") @Min(1) @Max(24) int months) {
        return new PlannedDuration(service.averagePlannedLoanDays(months));
    }

    record PlannedDuration(BigDecimal averageDays) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ProblemDetail invalidRequest(MethodArgumentNotValidException error) {
        var firstError = error.getBindingResult().getFieldError();
        String detail = firstError == null ? "Bitte prüfe deine Eingaben." : firstError.getDefaultMessage();
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    record BorrowRequest(
            @NotNull(message = "Bitte wähle ein Gerät.")
            @Positive(message = "Bitte wähle ein gültiges Gerät.") Long deviceId,
            @NotBlank(message = "Bitte gib einen Namen ein.")
            @Size(max = 80, message = "Der Name darf höchstens 80 Zeichen lang sein.") String borrowerName,
            @NotNull(message = "Bitte gib eine Ausleihdauer an.")
            @Min(value = 1, message = "Die Ausleihdauer beträgt mindestens einen Tag.")
            @Max(value = LoanService.MAX_INITIAL_DAYS - 1, message = "Die Ausleihdauer beträgt höchstens 14 Tage.") Integer days) {
    }

    record RegisterDeviceRequest(
            @NotBlank(message = "Bitte gib eine Inventarnummer ein.")
            @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9-]{0,23}", message = "Die Inventarnummer darf höchstens 24 Buchstaben, Ziffern oder Bindestriche enthalten.") String inventoryCode,
            @NotBlank(message = "Bitte gib einen Gerätenamen ein.")
            @Size(max = 100, message = "Der Gerätename darf höchstens 100 Zeichen lang sein.") String name,
            @NotBlank(message = "Bitte gib eine Kategorie ein.")
            @Size(max = 80, message = "Die Kategorie darf höchstens 80 Zeichen lang sein.") String category) {
    }

    record BatchReturnRequest(
            @NotEmpty(message = "Bitte gib mindestens eine Ausleihe an.")
            List<@NotNull(message = "Bitte gib eine Ausleih-ID an.")
                    @Positive(message = "Bitte gib eine gültige Ausleih-ID an.") Long> loanIds) {
    }

    record ExtendRequest(
            @NotNull(message = "Bitte gib die Dauer der Verlängerung an.")
            @Min(value = 1, message = "Die Verlängerung beträgt mindestens einen Tag.")
            @Max(value = Loan.MAX_EXTENSION_DAYS, message = "Die Verlängerung beträgt höchstens sieben Tage.") Integer days) {
    }
}
