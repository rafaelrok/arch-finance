package org.archfinance.consent.config;

import org.archfinance.shared.PlatformConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = "org.archfinance.consent")
@Import(PlatformConfiguration.class)
public class ConsentApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConsentApplication.class, args);
    }
}
