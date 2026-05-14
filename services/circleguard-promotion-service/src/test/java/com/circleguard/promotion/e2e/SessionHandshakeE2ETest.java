package com.circleguard.promotion.e2e;

import com.circleguard.promotion.controller.SessionHandshakeController;
import com.circleguard.promotion.service.MacSessionRegistry;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SessionHandshakeController.class)
@AutoConfigureMockMvc(addFilters = false)
@Tag("e2e")
class SessionHandshakeE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MacSessionRegistry sessionRegistry;

    @Test
    void handshake_ShouldRegisterMacSession() throws Exception {
        mockMvc.perform(post("/api/v1/sessions/handshake")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"macAddress\":\"AA:BB:CC:DD:EE:FF\",\"anonymousId\":\"user-900\"}"))
                .andExpect(status().isOk());

        verify(sessionRegistry).registerSession("AA:BB:CC:DD:EE:FF", "user-900");
    }
}
