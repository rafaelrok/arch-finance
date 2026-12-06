package org.archfinance.investments.config;

import org.archfinance.investments.adapter.out.jdbc.JdbcInvestmentRepository;
import org.archfinance.investments.application.port.in.ReadInvestments;
import org.archfinance.investments.application.service.InvestmentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration(proxyBeanMethods = false)
class InvestmentsWiring {
    @Bean
    ReadInvestments readInvestments(JdbcClient jdbc) {
        return new InvestmentService(new JdbcInvestmentRepository(jdbc));
    }
}
