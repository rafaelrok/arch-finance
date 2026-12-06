package org.archfinance.advisor.application.port.out;

import java.util.UUID;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;

public interface FinancialTools {
    Portfolio portfolio(String subject, UUID consentId);
    Simulation simulate(String subject, UUID consentId, String destination);
}
