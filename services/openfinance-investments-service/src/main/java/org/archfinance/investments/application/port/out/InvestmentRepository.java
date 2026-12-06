package org.archfinance.investments.application.port.out;

import java.util.List;
import org.archfinance.investments.domain.Investment;

public interface InvestmentRepository {
    List<Investment> findBySubject(String subject);
}
