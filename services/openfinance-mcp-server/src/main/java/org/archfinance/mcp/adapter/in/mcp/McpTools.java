package org.archfinance.mcp.adapter.in.mcp;

import java.util.UUID;
import java.util.function.Supplier;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.archfinance.mcp.application.port.in.InvestmentTools;
import org.archfinance.mcp.domain.ToolAccess;
import org.archfinance.shared.ApiFailure;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.RequestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class McpTools {
    private static final Logger LOG = LoggerFactory.getLogger(McpTools.class);
    private final InvestmentTools tools;
    private final DemoAuth auth;
    private final JsonMapper json;

    public McpTools(InvestmentTools tools, DemoAuth auth, JsonMapper json) {
        this.tools = tools;
        this.auth = auth;
        this.json = json;
    }

    @McpTool(name = "get_investment_portfolio", description = "Read a synthetic investment portfolio",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public CallToolResult portfolio(McpTransportContext context,
            @McpToolParam(description = "Consent UUID", required = true) UUID consentId) {
        return invoke(consentId, () -> tools.getPortfolio(access(context, consentId)));
    }

    @McpTool(name = "simulate_portability", description = "Simulate asset portability without a transfer",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public CallToolResult simulate(McpTransportContext context,
            @McpToolParam(description = "Consent UUID", required = true) UUID consentId,
            @McpToolParam(description = "DEMO_A or DEMO_B", required = true) String destination) {
        return invoke(consentId, () -> tools.simulatePortability(access(context, consentId), destination));
    }

    private ToolAccess access(McpTransportContext context, UUID consentId) {
        return new ToolAccess(consentId, auth.internalSubject(
                (String) context.get(DemoAuth.INTERNAL_KEY), (String) context.get(DemoAuth.SUBJECT)));
    }

    private CallToolResult invoke(UUID consentId, Supplier<?> action) {
        if (consentId == null) return error("INVALID_ARGUMENTS");
        return RequestContext.withConsent(consentId, () -> {
            try {
                Object result = action.get();
                RequestContext.event(LOG, "mcp.tool.completed");
                return CallToolResult.builder().addTextContent(json.writeValueAsString(result)).build();
            } catch (ApiFailure failure) {
                RequestContext.event(LOG, "mcp.tool.rejected");
                return error(failure.status() == HttpStatus.FORBIDDEN ? "CONSENT_DENIED" : "UPSTREAM_UNAVAILABLE");
            } catch (IllegalArgumentException failure) {
                return error("INVALID_ARGUMENTS");
            }
        });
    }

    private CallToolResult error(String code) {
        return CallToolResult.builder().isError(true).addTextContent(code).build();
    }
}
