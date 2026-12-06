package org.archfinance.mcp.application.port.out;

import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;

public interface InvestmentsGateway {
    Portfolio portfolio(ToolAccess access);
    Simulation simulate(ToolAccess access, String destination);
}
