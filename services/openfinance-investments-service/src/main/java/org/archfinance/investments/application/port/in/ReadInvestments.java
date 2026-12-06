package org.archfinance.investments.application.port.in;

import java.util.List;
import org.archfinance.investments.domain.Investment;
import org.archfinance.investments.domain.Portability;

public interface ReadInvestments {
    List<Investment> portfolio(String subject);
    Portability simulate(String subject, String destination);
}
