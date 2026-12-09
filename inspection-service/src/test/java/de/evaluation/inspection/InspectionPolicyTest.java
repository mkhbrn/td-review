package de.evaluation.inspection;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InspectionPolicyTest {
    private final InspectionPolicy policy = new InspectionPolicy();

    @Test
    void usesCategorySpecificThresholdWithoutCaseOrWhitespaceSensitivity() {
        assertThat(policy.recommend(" Projektor ", 1)).isEqualTo(new InspectionPolicy.Recommendation(3, 2));
    }

    @Test
    void returnsZeroWhenTheThresholdIsReachedOrExceeded() {
        assertThat(policy.recommend("Tablet", 1)).isEqualTo(new InspectionPolicy.Recommendation(1, 0));
        assertThat(policy.recommend("Tablet", Long.MAX_VALUE)).isEqualTo(new InspectionPolicy.Recommendation(1, 0));
    }

    @Test
    void appliesTheDefaultForNewCategories() {
        assertThat(policy.recommend("Neue Kategorie", 0)).isEqualTo(new InspectionPolicy.Recommendation(5, 5));
    }
}
