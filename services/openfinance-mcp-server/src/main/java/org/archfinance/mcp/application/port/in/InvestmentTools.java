package org.archfinance.mcp.application.port.in;

import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;

public interface InvestmentTools {
    Portfolio getPortfolio(ToolAccess access);
    Simulation simulatePortability(ToolAccess access, String destination);
}
