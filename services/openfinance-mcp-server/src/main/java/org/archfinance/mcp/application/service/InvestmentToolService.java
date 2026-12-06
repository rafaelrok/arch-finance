package org.archfinance.mcp.application.service;

import org.archfinance.mcp.application.port.in.InvestmentTools;
import org.archfinance.mcp.application.port.out.ConsentAuthorization;
import org.archfinance.mcp.application.port.out.InvestmentsGateway;
import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.mcp.domain.ToolAccess.Scope;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;

public record InvestmentToolService(ConsentAuthorization consent, InvestmentsGateway investments)
        implements InvestmentTools {
    @Override
    public Portfolio getPortfolio(ToolAccess access) {
        consent.require(access, Scope.INVESTMENTS_READ);
        return investments.portfolio(access);
    }

    @Override
    public Simulation simulatePortability(ToolAccess access, String destination) {
        if (!"DEMO_A".equals(destination) && !"DEMO_B".equals(destination)) {
            throw new IllegalArgumentException("Unknown destination");
        }
        consent.require(access, Scope.PORTABILITY_SIMULATE);
        return investments.simulate(access, destination);
    }
}
