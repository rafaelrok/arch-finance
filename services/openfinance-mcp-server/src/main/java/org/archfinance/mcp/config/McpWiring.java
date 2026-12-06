package org.archfinance.mcp.config;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import io.modelcontextprotocol.common.McpTransportContext;
import org.archfinance.mcp.adapter.out.http.ConsentHttpGateway;
import org.archfinance.mcp.adapter.out.http.InvestmentsHttpGateway;
import org.archfinance.mcp.application.port.in.InvestmentTools;
import org.archfinance.mcp.application.service.InvestmentToolService;
import org.archfinance.shared.ApiFailure;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.InternalHttp;
import org.springframework.ai.mcp.customizer.McpServerCustomizer;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStatelessServerTransport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
class McpWiring {
    @Bean
    InternalHttp internalHttp(RestClient.Builder builder, DemoAuth auth) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        return new InternalHttp(builder.requestFactory(factory), auth);
    }

    @Bean
    InvestmentTools investmentTools(InternalHttp http, @Value("${arch.consent-url}") String consent,
            @Value("${arch.investments-url}") String investments) {
        return new InvestmentToolService(new ConsentHttpGateway(http.service(consent)),
                new InvestmentsHttpGateway(http.service(investments)));
    }

    @Bean
    McpServerCustomizer<WebMvcStatelessServerTransport.Builder> transportContext() {
        return builder -> builder.contextExtractor(request -> McpTransportContext.create(Map.of(
                DemoAuth.INTERNAL_KEY, request.headers().firstHeader(DemoAuth.INTERNAL_KEY),
                DemoAuth.SUBJECT, request.headers().firstHeader(DemoAuth.SUBJECT))));
    }

    @Bean
    FilterRegistrationBean<jakarta.servlet.Filter> mcpAccessFilter(DemoAuth auth) {
        var filter = new FilterRegistrationBean<jakarta.servlet.Filter>((req, res, chain) -> {
            var request = (jakarta.servlet.http.HttpServletRequest) req;
            var response = (jakarta.servlet.http.HttpServletResponse) res;
            if (request.getHeader("Origin") != null) {
                response.sendError(403);
                return;
            }
            try {
                auth.internalSubject(request.getHeader(DemoAuth.INTERNAL_KEY), request.getHeader(DemoAuth.SUBJECT));
            } catch (ApiFailure denied) {
                response.sendError(403);
                return;
            }
            chain.doFilter(req, res);
        });
        filter.addUrlPatterns("/mcp");
        return filter;
    }
}
