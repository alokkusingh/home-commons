package com.alok.home.commons.audit.client.autoconfigure;

import com.alok.home.commons.audit.client.AuditEventClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@AutoConfiguration
public class AuditEventAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AuditEventClient auditEventClient(
            RestTemplateBuilder builder,
            @Value("${AUDIT_SERVICE_URL:${audit.service-url:}}") String serviceUrl,
            @Value("${AUDIT_INGEST_API_KEY:${audit.ingest.api-key:}}") String apiKey
    ) {
        RestTemplate restTemplate = builder
                .setConnectTimeout(Duration.ofMillis(300))
                .setReadTimeout(Duration.ofMillis(700))
                .build();
        return new AuditEventClient(restTemplate, serviceUrl, apiKey);
    }
}