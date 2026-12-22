package com.alok.home.commons.audit.client;

import com.alok.home.commons.audit.model.AuditEventCategory;
import com.alok.home.commons.audit.model.AuditEventRequest;
import com.alok.home.commons.audit.model.AuditOutcome;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import static org.springframework.http.HttpMethod.POST;

class AuditEventClientTest {

    @Test
    void sendsSharedRequestAndIngestionKey() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        AuditEventClient client = new AuditEventClient(restTemplate, "http://audit/events", "test-key");
        AuditEventRequest event = new AuditEventRequest(
                "admin@example.test",
                AuditEventCategory.API_CALL,
                "test-service",
                "GET /test",
                "GET",
                "/test",
                AuditOutcome.SUCCESS,
                200);
        server.expect(requestTo("http://audit/events"))
                .andExpect(method(POST))
                .andExpect(header("X-Audit-Key", "test-key"))
                .andExpect(content().json("""
                        {"actor":"admin@example.test","category":"API_CALL","source":"test-service",
                         "action":"GET /test","httpMethod":"GET","requestPath":"/test",
                         "outcome":"SUCCESS","statusCode":200}
                        """))
                .andRespond(withSuccess());

        client.record(event);

        server.verify();
    }

    @Test
    void doesNotSendWhenConfigurationIsMissing() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        AuditEventClient client = new AuditEventClient(restTemplate, "", "test-key");

        client.record(null);

        server.verify();
    }

    @Test
    void swallowsRejectionSoAuditingDoesNotBreakCaller() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        AuditEventClient client = new AuditEventClient(restTemplate, "http://audit/events", "test-key");
        server.expect(requestTo("http://audit/events"))
                .andRespond(withBadRequest());

        client.record(new AuditEventRequest(
                "system", AuditEventCategory.SCHEDULED_ACTIVITY, "test-service", "job", null, null,
                AuditOutcome.FAILURE, null));

        server.verify();
    }
}