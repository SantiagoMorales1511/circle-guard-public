package com.circleguard.promotion.integration;

import com.circleguard.promotion.listener.SurveyListener;
import com.circleguard.promotion.service.HealthStatusService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@Tag("integration")
class SurveyEventIntegrationTest {

    @Mock
    private HealthStatusService healthStatusService;

    @InjectMocks
    private SurveyListener surveyListener;

    @Test
    void onSurveySubmitted_ShouldPromoteUserToSuspect() {
        Map<String, Object> event = Map.of(
                "anonymousId", "student-101",
                "hasSymptoms", true
        );

        surveyListener.onSurveySubmitted(event);

        verify(healthStatusService).updateStatus("student-101", "SUSPECT");
    }

    @Test
    void onCertificateValidated_ShouldRestoreUserToActive() {
        Map<String, Object> event = Map.of(
                "anonymousId", "student-101",
                "status", "APPROVED"
        );

        surveyListener.onCertificateValidated(event);

        verify(healthStatusService).updateStatus("student-101", "ACTIVE");
    }

    @Test
    void onCertificateValidated_ShouldIgnoreNonApprovedStatus() {
        Map<String, Object> event = Map.of(
                "anonymousId", "student-101",
                "status", "REJECTED"
        );

        surveyListener.onCertificateValidated(event);

        verify(healthStatusService, never()).updateStatus("student-101", "ACTIVE");
    }
}
