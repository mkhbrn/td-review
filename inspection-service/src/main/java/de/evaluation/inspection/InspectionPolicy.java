package de.evaluation.inspection;

import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
class InspectionPolicy {
    private static final int DEFAULT_THRESHOLD = 5;
    private static final Map<String, Integer> THRESHOLDS = Map.of(
            "tablet", 1,
            "projektor", 3,
            "mikrofon", 6
    );

    Recommendation recommend(String category, long completedLoans) {
        int threshold = THRESHOLDS.getOrDefault(category.strip().toLowerCase(Locale.ROOT), DEFAULT_THRESHOLD);
        int remainingLoans = (int) Math.max(0, threshold - completedLoans);
        return new Recommendation(threshold, remainingLoans);
    }

    record Recommendation(int threshold, int remainingLoans) {
    }
}
