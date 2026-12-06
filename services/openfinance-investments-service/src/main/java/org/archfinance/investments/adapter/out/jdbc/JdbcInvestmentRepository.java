package org.archfinance.investments.adapter.out.jdbc;

import java.util.List;
import org.archfinance.investments.application.port.out.InvestmentRepository;
import org.archfinance.investments.domain.Investment;
import org.springframework.jdbc.core.simple.JdbcClient;

public record JdbcInvestmentRepository(JdbcClient jdbc) implements InvestmentRepository {
    @Override
    public List<Investment> findBySubject(String subject) {
        return jdbc.sql("select ticker, quantity, amount_brl, transferable from investments where subject = ? order by ticker")
                .param(subject)
                .query((rs, row) -> new Investment(rs.getString("ticker"), rs.getBigDecimal("quantity"),
                        rs.getBigDecimal("amount_brl"), rs.getBoolean("transferable"))).list();
    }
}
