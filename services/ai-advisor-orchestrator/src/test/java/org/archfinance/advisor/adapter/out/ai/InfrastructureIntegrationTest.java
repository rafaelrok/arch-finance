package org.archfinance.advisor.adapter.out.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.archfinance.advisor.adapter.out.memory.RedisChatMemoryStore;
import org.archfinance.shared.ai.EmbeddingProfiles.EmbeddingSpace;
import org.archfinance.shared.ai.HashEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.lifecycle.Startables;

@DisabledIfSystemProperty(named = "skipInfraTests", matches = "true")
class InfrastructureIntegrationTest {
    @Test
    void retrievesCurrentNormsRepromptsAndExpiresSanitizedMemory() throws Exception {
        try (var pg = new GenericContainer<>("pgvector/pgvector:0.8.2-pg17")
                     .withEnv("POSTGRES_PASSWORD", "integration").withExposedPorts(5432)
                     .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\s", 2));
             var redis = new GenericContainer<>("redis:7.4-alpine").withExposedPorts(6379)) {
            Startables.deepStart(pg, redis).join();
            var factory = new LettuceConnectionFactory(new RedisStandaloneConfiguration(redis.getHost(),
                    redis.getMappedPort(6379)));
            factory.afterPropertiesSet();
            try {
                runScenario(pg, new StringRedisTemplate(factory));
            } finally {
                factory.destroy();
            }
        }
    }

    private void runScenario(GenericContainer<?> pg, StringRedisTemplate redis) throws InterruptedException {
        var embedding = new EmbeddingSpace("test:hash:256", 256, new HashEmbeddingModel());
        var pgvector = PgVectorEmbeddingStore.builder().host(pg.getHost()).port(pg.getMappedPort(5432))
                .database("postgres").user("postgres").password("integration").table("regulations")
                .dimension(256).build();

        String safe = new PiiAndSecurityInputGuardrail().sanitize("Portabilidade de investimentos CPF 123.456.789-00");
        var vector = embedding.model().embed(safe).content();
        pgvector.add(vector, segment("ACTIVE", "2026-01-02", "OPEN_FINANCE", embedding.id(), "norma-ativa"));
        pgvector.add(vector, segment("ARCHIVED", "2020-01-02", "OPEN_FINANCE", embedding.id(), "norma-arquivada"));
        pgvector.add(vector, segment("ACTIVE", "2027-01-02", "OPEN_FINANCE", embedding.id(), "norma-futura"));
        pgvector.add(vector, segment("ACTIVE", "2026-01-02", "OUTRO", embedding.id(), "outro-dominio"));
        pgvector.add(vector, segment("ACTIVE", "2026-01-02", "OPEN_FINANCE", "outro:espaco", "outro-espaco"));
        var clock = Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneOffset.UTC);
        var retrieval = RegulationRetrieval.create(pgvector, embedding, clock);
        var memory = new RedisChatMemoryStore(redis, Duration.ofSeconds(3), 3);
        var calls = new AtomicInteger();
        ChatModel deterministic = new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                String prompt = request.messages().toString();
                assertTrue(prompt.contains("https://example.test/norma-ativa"));
                assertFalse(prompt.contains("norma-arquivada"));
                assertFalse(prompt.contains("norma-futura"));
                assertFalse(prompt.contains("outro-dominio"));
                assertFalse(prompt.contains("outro-espaco"));
                assertFalse(prompt.contains("123.456.789-00"));
                String text = calls.incrementAndGet() == 1
                        ? "Rentabilidade garantida."
                        : "Consulte a norma indicada. Identificador de teste 12345678900.";
                return ChatResponse.builder().aiMessage(AiMessage.from(text)).build();
            }
        };
        var explanation = new RegulatedExplanation(retrieval, deterministic, memory, new FinancialComplianceOutputGuardrail());
        var session = UUID.randomUUID();
        var answer = explanation.explain("alice", session, safe);

        assertEquals(2, calls.get());
        assertTrue(answer.reprompted());
        assertEquals(List.of("norma-ativa"), answer.sources().stream().map(source -> source.regulation()).toList());
        assertTrue(answer.answer().contains("[CPF_MASCARADO]"));
        assertFalse(answer.answer().contains("12345678900"));
        assertFalse(answer.answer().contains("Rentabilidade garantida"));
        assertTrue(answer.answer().endsWith(FinancialComplianceOutputGuardrail.DISCLAIMER));

        String memoryId = "alice:" + session;
        assertEquals(2, memory.getMessages(memoryId).size());
        assertEquals(safe, ((UserMessage) memory.getMessages(memoryId).getFirst()).singleText());
        assertTrue(memory.getMessages("bob:" + session).isEmpty());
        Long ttl = redis.getExpire("arch-finance:chat:" + memoryId, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertNotNull(ttl);
        assertTrue(ttl > 0 && ttl <= 3000);
        long deadline = System.nanoTime() + Duration.ofSeconds(6).toNanos();
        while (!memory.getMessages(memoryId).isEmpty() && System.nanoTime() < deadline) Thread.sleep(100);
        assertTrue(memory.getMessages(memoryId).isEmpty());
    }

    private TextSegment segment(String status, String date, String domain, String space, String regulation) {
        return TextSegment.from("Portabilidade de investimentos. Verifique os requisitos aplicáveis.",
                Metadata.from(Map.of("status", status, "domain", domain, "effective_date", date,
                        "embedding_space", space, "regulation", regulation, "version", "v1",
                        "category", "PORTABILIDADE", "source", "https://example.test/" + regulation)));
    }
}
