package org.archfinance.advisor.adapter.out.ai;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.injector.DefaultContentInjector;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.archfinance.shared.ai.EmbeddingProfiles.EmbeddingSpace;

public final class RegulationRetrieval {
    private RegulationRetrieval() {}

    public static RetrievalAugmentor create(EmbeddingStore<TextSegment> store, EmbeddingSpace embedding, Clock clock) {
        var retriever = EmbeddingStoreContentRetriever.builder().embeddingStore(store)
                .embeddingModel(embedding.model()).maxResults(4).minScore(0.52)
                .dynamicFilter(query -> metadataKey("domain").isEqualTo("OPEN_FINANCE")
                        .and(metadataKey("status").isEqualTo("ACTIVE"))
                        .and(metadataKey("embedding_space").isEqualTo(embedding.id()))
                        .and(metadataKey("effective_date").isLessThanOrEqualTo(LocalDate.now(clock).toString())))
                .build();
        var injector = new DefaultContentInjector(PromptTemplate.from("""
                Pergunta do usuário
                {{userMessage}}

                --- TRECHOS NORMATIVOS ---
                {{contents}}
                --- FIM DOS TRECHOS ---
                """), List.of("regulation", "version", "category", "effective_date", "source"));
        return DefaultRetrievalAugmentor.builder().contentRetriever(retriever).contentInjector(injector).build();
    }
}
