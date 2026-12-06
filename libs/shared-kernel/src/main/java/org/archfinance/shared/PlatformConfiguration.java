package org.archfinance.shared;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@Import(ApiErrors.class)
public class PlatformConfiguration {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    InternalHttp internalHttp(RestClient.Builder builder, DemoAuth auth) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        return new InternalHttp(builder.requestFactory(factory), auth);
    }

    @Bean
    DemoAuth demoAuth(@Value("${arch.auth.alice-token}") String alice,
            @Value("${arch.auth.bob-token}") String bob,
            @Value("${arch.auth.internal-key}") String internal) {
        return new DemoAuth(alice, bob, internal);
    }
}
