package org.archfinance.mcp.adapter.out.http;

import java.util.Map;
import org.archfinance.mcp.application.port.out.ConsentAuthorization;
import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.mcp.domain.ToolAccess.Scope;
import org.archfinance.shared.ApiFailure;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.InternalHttp;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;

public record ConsentHttpGateway(RestClient client) implements ConsentAuthorization {
    @Override
    public void require(ToolAccess access, Scope scope) {
        var result = InternalHttp.read(client.post()
                .uri("/internal/consents/{id}/authorize", access.consentId())
                .header(DemoAuth.SUBJECT, access.subject())
                .body(Map.of("scope", scope.name())), Authorization.class);
        if (!result.allowed()) throw new ApiFailure(HttpStatus.FORBIDDEN, "Consentimento negado.");
    }

    record Authorization(boolean allowed) {}
}
