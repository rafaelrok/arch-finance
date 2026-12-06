package org.archfinance.ingestion.config;

import java.nio.file.Path;
import org.archfinance.ingestion.adapter.out.files.MarkdownKnowledgeSource;
import org.archfinance.ingestion.adapter.out.vector.PgVectorKnowledgeIndex;
import org.archfinance.ingestion.application.port.in.SeedKnowledge;
import org.archfinance.ingestion.application.service.SeedKnowledgeService;
import org.archfinance.shared.ai.EmbeddingProfiles;
import org.archfinance.shared.ai.EmbeddingProfiles.EmbeddingSpace;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

@Configuration(proxyBeanMethods = false)
@Import(EmbeddingProfiles.class)
class IngestionWiring {
    @Bean
    SeedKnowledge seedKnowledge(@Value("${arch.knowledge-directory}") Path directory, JdbcTemplate jdbc,
            PlatformTransactionManager transaction, JsonMapper json, EmbeddingSpace space) {
        return new SeedKnowledgeService(new MarkdownKnowledgeSource(directory),
                new PgVectorKnowledgeIndex(jdbc, new TransactionTemplate(transaction), json, space));
    }

    @Bean
    @ConditionalOnProperty(name = "arch.auto-seed", matchIfMissing = true)
    ApplicationRunner seedOnStartup(SeedKnowledge knowledge) {
        return args -> {
            var seed = knowledge.seed();
            LoggerFactory.getLogger(IngestionWiring.class).atInfo().addKeyValue("chunks", seed.chunks())
                    .addKeyValue("embeddingSpace", seed.embeddingSpace()).log("rag.seed.completed");
        };
    }
}
