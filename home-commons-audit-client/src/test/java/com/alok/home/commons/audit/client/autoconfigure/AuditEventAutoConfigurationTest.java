package com.alok.home.commons.audit.client.autoconfigure;

import com.alok.home.commons.audit.client.AuditEventClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.client.RestTemplateBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class AuditEventAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AuditEventAutoConfiguration.class))
            .withBean(RestTemplateBuilder.class, RestTemplateBuilder::new);

    @Test
    void providesAuditClientWithDefaultEmptyConfiguration() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(AuditEventClient.class));
    }
}