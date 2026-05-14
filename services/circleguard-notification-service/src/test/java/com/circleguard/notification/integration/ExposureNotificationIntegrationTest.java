package com.circleguard.notification.integration;

import com.circleguard.notification.service.ExposureNotificationListener;
import com.circleguard.notification.service.LmsService;
import com.circleguard.notification.service.NotificationDispatcher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@Tag("integration")
class ExposureNotificationIntegrationTest {

    @Mock
    private NotificationDispatcher dispatcher;

    @Mock
    private LmsService lmsService;

    @InjectMocks
    private ExposureNotificationListener listener;

    @Test
    void handleStatusChange_ShouldDispatchAndSync_WhenStatusIsRisky() {
        listener = new ExposureNotificationListener(dispatcher, new ObjectMapper(), lmsService);
        String eventJson = "{\"anonymousId\":\"user-445\",\"status\":\"SUSPECT\"}";

        listener.handleStatusChange(eventJson);

        verify(dispatcher).dispatch("user-445", "SUSPECT");
        verify(lmsService).syncRemoteAttendance("user-445", "SUSPECT");
    }

    @Test
    void handleStatusChange_ShouldSkipDispatch_WhenStatusIsActive() {
        listener = new ExposureNotificationListener(dispatcher, new ObjectMapper(), lmsService);
        String eventJson = "{\"anonymousId\":\"user-445\",\"status\":\"ACTIVE\"}";

        listener.handleStatusChange(eventJson);

        verifyNoInteractions(dispatcher);
        verifyNoInteractions(lmsService);
    }
}
