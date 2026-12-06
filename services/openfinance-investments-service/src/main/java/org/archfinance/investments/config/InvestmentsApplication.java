package org.archfinance.investments.config;

import org.archfinance.shared.PlatformConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = "org.archfinance.investments")
@Import(PlatformConfiguration.class)
public class InvestmentsApplication {
    public static void main(String[] args) {
        SpringApplication.run(InvestmentsApplication.class, args);
    }
}
