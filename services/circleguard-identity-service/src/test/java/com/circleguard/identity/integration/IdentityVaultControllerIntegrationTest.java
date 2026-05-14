package com.circleguard.identity.integration;

import com.circleguard.identity.config.SecurityConfig;
import com.circleguard.identity.controller.IdentityVaultController;
import com.circleguard.identity.service.IdentityVaultService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IdentityVaultController.class)
@Import(SecurityConfig.class)
@Tag("integration")
class IdentityVaultControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IdentityVaultService vaultService;

    @MockBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void mapIdentity_ShouldReturnAnonymousId() throws Exception {
        UUID anonymousId = UUID.randomUUID();
        when(vaultService.getOrCreateAnonymousId("student@circleguard.edu")).thenReturn(anonymousId);

        mockMvc.perform(post("/api/v1/identities/map")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"realIdentity\":\"student@circleguard.edu\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.anonymousId").value(anonymousId.toString()));
    }

    @Test
    void lookupIdentity_ShouldEmitAuditEvent() throws Exception {
        UUID anonymousId = UUID.randomUUID();
        when(vaultService.resolveRealIdentity(anonymousId)).thenReturn("student@circleguard.edu");

        mockMvc.perform(get("/api/v1/identities/lookup/{id}", anonymousId)
                        .with(user("health-center").authorities(() -> "identity:lookup")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.realIdentity").value("student@circleguard.edu"));

        verify(kafkaTemplate).send(org.mockito.ArgumentMatchers.eq("audit.identity.accessed"), org.mockito.ArgumentMatchers.any());
    }
}
