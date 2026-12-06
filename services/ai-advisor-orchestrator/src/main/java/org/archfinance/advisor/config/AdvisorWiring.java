package org.archfinance.advisor.config;

import java.time.Clock;
import java.time.Duration;
import javax.sql.DataSource;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.archfinance.advisor.adapter.out.ai.DeterministicChatModel;
import org.archfinance.advisor.adapter.out.ai.FinancialComplianceOutputGuardrail;
import org.archfinance.advisor.adapter.out.ai.PiiAndSecurityInputGuardrail;
import org.archfinance.advisor.adapter.out.ai.RegulatedExplanation;
import org.archfinance.advisor.adapter.out.ai.RegulationRetrieval;
import org.archfinance.advisor.adapter.out.mcp.LangChainMcpGateway;
import org.archfinance.advisor.adapter.out.memory.RedisChatMemoryStore;
import org.archfinance.advisor.application.port.in.AskAdvisor;
import org.archfinance.advisor.application.service.AdvisorService;
import org.archfinance.shared.DemoAuth;
import org.archfinance.shared.ai.EmbeddingProfiles;
import org.archfinance.shared.ai.EmbeddingProfiles.EmbeddingSpace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;

@Configuration(proxyBeanMethods = false)
@Import(EmbeddingProfiles.class)
class AdvisorWiring {
    @Bean
    RedisChatMemoryStore chatMemory(StringRedisTemplate redis, @Value("${arch.memory.ttl}") Duration ttl,
            @Value("${arch.memory.max-turns}") int maxTurns) {
        return new RedisChatMemoryStore(redis, ttl, maxTurns);
    }

    @Bean
    AskAdvisor advisor(@Value("${arch.mcp-url}") String mcpUrl, DemoAuth auth, JsonMapper json,
            ObservationRegistry observations, Tracer tracer, Propagator propagator, Clock clock,
            EmbeddingSpace space, DataSource vectorDataSource, ChatModel chat, RedisChatMemoryStore memory) {
        var store = PgVectorEmbeddingStore.datasourceBuilder().datasource(vectorDataSource).table("regulations")
                .dimension(space.dimension()).createTable(false).skipCreateVectorExtension(true).build();
        var explanation = new RegulatedExplanation(RegulationRetrieval.create(store, space, clock), chat,
                memory, new FinancialComplianceOutputGuardrail());
        return new AdvisorService(new PiiAndSecurityInputGuardrail(),
                new LangChainMcpGateway(mcpUrl, auth, json, observations, tracer, propagator), explanation);
    }

    @Bean
    @Profile("!openai & !ollama")
    ChatModel demoChat() {
        return new DeterministicChatModel();
    }

    @Bean
    @Profile("openai & !ollama")
    ChatModel openAiChat(@Value("${OPENAI_API_KEY}") String key,
            @Value("${OPENAI_CHAT_MODEL:gpt-4.1-mini}") String model) {
        return OpenAiChatModel.builder().apiKey(key).modelName(model).temperature(0.0)
                .maxCompletionTokens(800).timeout(Duration.ofSeconds(25)).maxRetries(1).build();
    }

    @Bean
    @Profile("ollama & !openai")
    ChatModel ollamaChat(@Value("${OLLAMA_BASE_URL:http://localhost:11434}") String url,
            @Value("${OLLAMA_CHAT_MODEL:qwen2.5:7b}") String model) {
        return OllamaChatModel.builder().baseUrl(url).modelName(model).temperature(0.0)
                .numPredict(800).timeout(Duration.ofSeconds(35)).build();
    }
}
