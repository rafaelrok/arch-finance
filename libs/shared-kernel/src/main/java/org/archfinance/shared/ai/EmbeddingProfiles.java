package org.archfinance.shared.ai;

import java.time.Duration;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
public class EmbeddingProfiles {
    @Bean
    @Profile("!openai & !ollama")
    public EmbeddingSpace demoEmbedding() {
        return new EmbeddingSpace("demo:hash-v1:256", 256, new HashEmbeddingModel());
    }

    @Bean
    @Profile("openai & !ollama")
    EmbeddingSpace openAiEmbedding(@Value("${OPENAI_API_KEY}") String key,
            @Value("${OPENAI_EMBEDDING_MODEL:text-embedding-3-small}") String name,
            @Value("${OPENAI_EMBEDDING_DIMENSION:1536}") int dimension) {
        EmbeddingModel model = OpenAiEmbeddingModel.builder().apiKey(key).modelName(name)
                .dimensions(dimension).timeout(Duration.ofSeconds(20)).maxRetries(1).build();
        return new EmbeddingSpace("openai:" + name + ":" + dimension, dimension, model);
    }

    @Bean
    @Profile("ollama & !openai")
    EmbeddingSpace ollamaEmbedding(@Value("${OLLAMA_BASE_URL:http://localhost:11434}") String baseUrl,
            @Value("${OLLAMA_EMBEDDING_MODEL:nomic-embed-text}") String name,
            @Value("${OLLAMA_EMBEDDING_DIMENSION:768}") int dimension) {
        EmbeddingModel model = OllamaEmbeddingModel.builder().baseUrl(baseUrl).modelName(name)
                .dimensions(dimension).timeout(Duration.ofSeconds(30)).build();
        return new EmbeddingSpace("ollama:" + name + ":" + dimension, dimension, model);
    }

    public record EmbeddingSpace(String id, int dimension, EmbeddingModel model) {}
}
