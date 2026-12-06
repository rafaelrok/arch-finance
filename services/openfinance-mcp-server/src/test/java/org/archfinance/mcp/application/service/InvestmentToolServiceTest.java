package org.archfinance.mcp.application.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.archfinance.mcp.application.port.out.InvestmentsGateway;
import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;
import org.junit.jupiter.api.Test;

class InvestmentToolServiceTest {
    @Test
    void eachToolChecksItsScopeBeforeReadingInvestments() {
        var events = new ArrayList<String>();
        var access = new ToolAccess(UUID.randomUUID(), "alice");
        var service = new InvestmentToolService((requested, scope) -> {
            assertEquals(access, requested);
            events.add(scope.name());
        }, observedGateway(events));
        service.getPortfolio(access);
        service.simulatePortability(access, "DEMO_A");
        assertEquals(List.of("INVESTMENTS_READ", "portfolio", "PORTABILITY_SIMULATE", "simulate"), events);
    }

    @Test
    void denialPreventsBothDataReads() {
        var events = new ArrayList<String>();
        var service = new InvestmentToolService((access, scope) -> { throw new SecurityException(); },
                observedGateway(events));
        var access = new ToolAccess(UUID.randomUUID(), "alice");
        assertThrows(SecurityException.class, () -> service.getPortfolio(access));
        assertThrows(SecurityException.class, () -> service.simulatePortability(access, "DEMO_A"));
        assertTrue(events.isEmpty());
    }

    private InvestmentsGateway observedGateway(List<String> events) {
        return new InvestmentsGateway() {
            @Override
            public Portfolio portfolio(ToolAccess access) {
                events.add("portfolio");
                return new Portfolio(List.of());
            }

            @Override
            public Simulation simulate(ToolAccess access, String destination) {
                events.add("simulate");
                return new Simulation(destination, List.of(), List.of(), java.math.BigDecimal.ZERO);
            }
        };
    }
}
