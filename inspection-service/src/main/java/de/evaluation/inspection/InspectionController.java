package de.evaluation.inspection;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class InspectionController {
    private final InspectionPolicy policy;

    InspectionController(InspectionPolicy policy) {
        this.policy = policy;
    }

    @GetMapping("/api/inspection/recommendation")
    InspectionPolicy.Recommendation recommend(@RequestParam @NotBlank @Size(max = 60) String category,
                                              @RequestParam @PositiveOrZero long completedLoans) {
        return policy.recommend(category, completedLoans);
    }
}
