package com.circleguard.notification.service;

import freemarker.template.Configuration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TemplateServiceUnitTest {

    @Mock
    private Configuration freemarkerConfig;

    @Test
    @Tag("unit")
    void generatePushMetadata_ShouldReturnGuidelinesUrlForRiskStatuses() {
        TemplateService service = new TemplateService(freemarkerConfig);
        ReflectionTestUtils.setField(service, "guidelinesDeepLink", "circleguard://guidelines");

        var metadata = service.generatePushMetadata("SUSPECT");

        assertEquals("circleguard://guidelines", metadata.get("url"));
    }

    @Test
    @Tag("unit")
    void generateEmailContent_ShouldFallbackWhenTemplateFails() throws Exception {
        TemplateService service = new TemplateService(freemarkerConfig);
        when(freemarkerConfig.getTemplate("health_alert.ftl"))
                .thenThrow(new RuntimeException("template-missing"));

        String content = service.generateEmailContent("PROBABLE", "Ana");

        assertTrue(content.contains("PROBABLE"));
    }
}
