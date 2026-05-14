package com.circleguard.form.e2e;

import com.circleguard.form.controller.HealthSurveyController;
import com.circleguard.form.model.HealthSurvey;
import com.circleguard.form.service.HealthSurveyService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthSurveyController.class)
@Tag("e2e")
class SurveySubmitE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HealthSurveyService surveyService;

    @Test
    void submitSurvey_ShouldCompleteHttpFlow() throws Exception {
        HealthSurvey response = new HealthSurvey();
        response.setId(UUID.randomUUID());
        response.setAnonymousId(UUID.randomUUID());

        when(surveyService.submitSurvey(any(HealthSurvey.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/surveys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"anonymousId\":\"550e8400-e29b-41d4-a716-446655440000\",\"responses\":{}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.anonymousId").exists());
    }
}
