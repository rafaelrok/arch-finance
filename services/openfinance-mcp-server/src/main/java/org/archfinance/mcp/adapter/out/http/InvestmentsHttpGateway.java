package org.archfinance.mcp.adapter.out.http;

import org.archfinance.mcp.application.port.out.InvestmentsGateway;
import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.InternalHttp;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;
import org.springframework.web.client.RestClient;

public record InvestmentsHttpGateway(RestClient client) implements InvestmentsGateway {
    @Override
    public Portfolio portfolio(ToolAccess access) {
        return InternalHttp.read(client.get().uri("/internal/investments/{id}", access.consentId())
                .header(DemoAuth.SUBJECT, access.subject()), Portfolio.class);
    }

    @Override
    public Simulation simulate(ToolAccess access, String destination) {
        return InternalHttp.read(client.get().uri("/internal/investments/{id}/portability?destination={dest}",
                access.consentId(), destination).header(DemoAuth.SUBJECT, access.subject()), Simulation.class);
    }
}
