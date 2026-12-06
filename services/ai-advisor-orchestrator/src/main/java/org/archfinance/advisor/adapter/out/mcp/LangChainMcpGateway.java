package org.archfinance.advisor.adapter.out.mcp;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpApplicationErrorException;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.archfinance.advisor.application.port.out.FinancialTools;
import org.archfinance.shared.ApiFailure;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.InvestmentSnapshot.Portfolio;
import org.archfinance.shared.InvestmentSnapshot.Simulation;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

public record LangChainMcpGateway(String url, DemoAuth auth, JsonMapper json, ObservationRegistry observations,
                                  Tracer tracer, Propagator propagator) implements FinancialTools {
    @Override
    public Portfolio portfolio(String subject, UUID consentId) {
        return call(subject, "get_investment_portfolio", Map.of("consentId", consentId.toString()), Portfolio.class);
    }

    @Override
    public Simulation simulate(String subject, UUID consentId, String destination) {
        return call(subject, "simulate_portability", Map.of("consentId", consentId.toString(),
                "destination", destination), Simulation.class);
    }

    private <T> T call(String subject, String tool, Map<String, String> arguments, Class<T> type) {
        return Observation.createNotStarted("arch.mcp.client", observations).lowCardinalityKeyValue("tool", tool)
                .observe(() -> invoke(subject, tool, arguments, type));
    }

    private <T> T invoke(String subject, String tool, Map<String, String> arguments, Class<T> type) {
        var headers = new HashMap<>(Map.of(DemoAuth.INTERNAL_KEY, auth.internalKey(), DemoAuth.SUBJECT, subject));
        if (tracer.currentSpan() != null) {
            propagator.inject(tracer.currentSpan().context(), headers, Map::put);
        }
        var transport = StreamableHttpMcpTransport.builder().url(url).customHeaders(Map.copyOf(headers))
                .timeout(Duration.ofSeconds(10)).subsidiaryChannel(false).followRedirects(false).build();
        try (var client = DefaultMcpClient.builder().transport(transport).protocolVersion("2025-11-25")
                .initializationTimeout(Duration.ofSeconds(10)).toolExecutionTimeout(Duration.ofSeconds(10)).build()) {
            var result = client.executeTool(ToolExecutionRequest.builder().id(UUID.randomUUID().toString()).name(tool)
                    .arguments(json.writeValueAsString(arguments)).build());
            if (result.isError()) throw unavailable();
            return json.readValue(result.resultText(), type);
        } catch (McpApplicationErrorException e) {
            if ("CONSENT_DENIED".equals(e.getMessage())) {
                throw new ApiFailure(HttpStatus.FORBIDDEN, "Consentimento inválido para esta operação.");
            }
            throw unavailable();
        } catch (ApiFailure e) {
            throw e;
        } catch (RuntimeException e) {
            throw unavailable();
        }
    }

    private static ApiFailure unavailable() {
        return new ApiFailure(HttpStatus.BAD_GATEWAY, "Servidor MCP indisponível ou resposta inválida.");
    }
}
