package org.archfinance.shared;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(ApiErrors.class)
public class PlatformConfiguration {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DemoAuth demoAuth(@Value("${arch.auth.alice-token}") String alice,
            @Value("${arch.auth.bob-token}") String bob,
            @Value("${arch.auth.internal-key}") String internal) {
        return new DemoAuth(alice, bob, internal);
    }
}
