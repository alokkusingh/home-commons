package com.alok.home.commons.audit.client;

import com.alok.home.commons.audit.model.AuditEventRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

public class AuditEventClient {

    private static final Logger log = LoggerFactory.getLogger(AuditEventClient.class);

    private final RestTemplate restTemplate;
    private final String serviceUrl;
    private final String apiKey;

    public AuditEventClient(RestTemplate restTemplate, String serviceUrl, String apiKey) {
        this.restTemplate = restTemplate;
        this.serviceUrl = serviceUrl;
        this.apiKey = apiKey;
    }

    public void record(AuditEventRequest event) {
        if (serviceUrl.isBlank() || apiKey.isBlank()) {
            return;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Audit-Key", apiKey);
        try {
            restTemplate.postForEntity(serviceUrl, new HttpEntity<>(event, headers), Void.class);
        } catch (HttpStatusCodeException exception) {
            log.warn("Audit service rejected event with HTTP status {}", exception.getStatusCode().value());
        } catch (RestClientException exception) {
            Throwable cause = exception.getMostSpecificCause();
            log.warn("Unable to deliver event to the audit service ({})", cause.getClass().getSimpleName());
        } catch (RuntimeException exception) {
            log.warn("Unable to deliver event to the audit service ({})", exception.getClass().getSimpleName());
        }
    }
}