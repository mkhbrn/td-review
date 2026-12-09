package de.evaluation.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class DeviceInspectionServiceTest {
    private static final String REQUEST = "http://inspection/api/inspection/recommendation?category=Tablet&completedLoans=1";

    @Mock
    LoanRepository repository;

    private MockRestServiceServer server;
    private DeviceInspectionService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new DeviceInspectionService(repository, builder, "http://inspection");
        when(repository.findDevice(7)).thenReturn(Optional.of(new Device(7, "TB-07", "Tablet", "Tablet", true)));
        when(repository.countCompletedLoans(7)).thenReturn(1L);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"threshold\": 1, \"remainingLoans\": 0}",
            "{\"threshold\": 1, \"remainingLoans\": 0, \"status\": \"DUE\"}"
    })
    void reportsTheInspectionAtTheThresholdAsDue(String recommendation) {
        server.expect(requestTo(REQUEST)).andRespond(withSuccess(recommendation, MediaType.APPLICATION_JSON));

        assertThat(service.inspectDevice(7)).isEqualTo(new DeviceInspectionService.DeviceInspection(1, 1, 0, true));
        server.verify();
    }

    @Test
    void rejectsResponsesWithoutTheRemainingLoanCount() {
        server.expect(requestTo(REQUEST)).andRespond(withSuccess("""
                {"threshold": 1}
                """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.inspectDevice(7))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY));
        server.verify();
    }
}
