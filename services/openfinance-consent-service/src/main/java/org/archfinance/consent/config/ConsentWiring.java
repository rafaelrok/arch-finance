package org.archfinance.consent.config;

import java.time.Clock;
import org.archfinance.consent.adapter.out.jdbc.JdbcConsentRepository;
import org.archfinance.consent.application.port.in.ManageConsent;
import org.archfinance.consent.application.service.ConsentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration(proxyBeanMethods = false)
class ConsentWiring {
    @Bean
    ManageConsent manageConsent(JdbcClient jdbc, Clock clock) {
        return new ConsentService(new JdbcConsentRepository(jdbc), clock);
    }
}
