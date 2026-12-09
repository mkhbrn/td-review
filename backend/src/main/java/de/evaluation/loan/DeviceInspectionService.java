package de.evaluation.loan;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
class DeviceInspectionService {
    private final LoanRepository repository;
    private final RestClient client;

    DeviceInspectionService(LoanRepository repository, RestClient.Builder builder,
                            @Value("${app.inspection-service-url}") String serviceUrl) {
        this.repository = repository;
        this.client = builder.baseUrl(serviceUrl).build();
    }

    DeviceInspection inspectDevice(long deviceId) {
        Device device = repository.findDevice(deviceId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Das Gerät wurde nicht gefunden."));
        long completedLoans = repository.countCompletedLoans(deviceId);
        Recommendation recommendation = fetchRecommendation(device.category(), completedLoans);
        String status = recommendation.status();
        if (status == null) {
            status = recommendation.remainingLoans() == 0 ? "DUE" : "NOT_DUE";
        }
        return new DeviceInspection(completedLoans, recommendation.threshold(), recommendation.remainingLoans(),
                "DUE".equals(status));
    }

    private Recommendation fetchRecommendation(String category, long completedLoans) {
        Recommendation recommendation;
        try {
            recommendation = client.get()
                    .uri(uri -> uri.path("/api/inspection/recommendation")
                            .queryParam("category", "{category}")
                            .queryParam("completedLoans", "{completedLoans}")
                            .build(category, completedLoans))
                    .retrieve().body(Recommendation.class);
        } catch (ResourceAccessException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Der Prüfservice ist derzeit nicht erreichbar.", error);
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Der Prüfservice konnte keine Empfehlung liefern.", error);
        }

        if (recommendation == null || recommendation.threshold() == null || recommendation.remainingLoans() == null
                || recommendation.threshold() < 1 || recommendation.remainingLoans() < 0
                || recommendation.remainingLoans() > recommendation.threshold()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Der Prüfservice hat eine ungültige Empfehlung geliefert.");
        }
        return recommendation;
    }

    private record Recommendation(Integer threshold, Integer remainingLoans, String status) {
    }

    record DeviceInspection(long completedLoans, int threshold, int remainingLoans, boolean inspectionDue) {
    }
}
