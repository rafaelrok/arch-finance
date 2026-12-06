package org.archfinance.investments.application.service;

import java.util.List;
import java.util.Set;
import org.archfinance.investments.application.port.in.ReadInvestments;
import org.archfinance.investments.application.port.out.InvestmentRepository;
import org.archfinance.investments.domain.Investment;
import org.archfinance.investments.domain.Portability;

public record InvestmentService(InvestmentRepository repository) implements ReadInvestments {
    private static final Set<String> DESTINATIONS = Set.of("DEMO_A", "DEMO_B");

    @Override
    public List<Investment> portfolio(String subject) {
        return repository.findBySubject(subject);
    }

    @Override
    public Portability simulate(String subject, String destination) {
        if (destination == null || !DESTINATIONS.contains(destination)) {
            throw new IllegalArgumentException("Unknown destination");
        }
        return Portability.simulate(destination, portfolio(subject));
    }
}
