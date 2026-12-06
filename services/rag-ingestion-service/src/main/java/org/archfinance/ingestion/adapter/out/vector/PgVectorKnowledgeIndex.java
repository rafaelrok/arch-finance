package org.archfinance.ingestion.adapter.out.vector;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import org.archfinance.ingestion.domain.SeedResult;
import org.archfinance.ingestion.application.port.out.KnowledgeIndex;
import org.archfinance.ingestion.domain.Regulation;
import org.archfinance.shared.ai.EmbeddingProfiles.EmbeddingSpace;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

public record PgVectorKnowledgeIndex(JdbcTemplate jdbc, TransactionTemplate transaction,
                                    JsonMapper json, EmbeddingSpace space) implements KnowledgeIndex {
    @Override
    public SeedResult replace(List<Regulation> documents) {
        return transaction.execute(status -> {
            jdbc.queryForObject("select 1 from pg_advisory_xact_lock(80710838)", Integer.class);
            var splitter = DocumentSplitters.recursive(1000, 100);
            var chunks = documents.stream().flatMap(regulation -> {
                var metadata = Metadata.from(regulation.metadata()).put("embedding_space", space.id());
                return splitter.split(Document.from(regulation.text(), metadata)).stream();
            }).toList();
            var embeddings = space.model().embedAll(chunks).content();
            if (embeddings.size() != chunks.size()) throw new IllegalStateException("Embedding count mismatch");

            jdbc.update("delete from regulations where metadata->>'embedding_space' = ?", space.id());
            jdbc.batchUpdate("""
                    insert into regulations (embedding_id, embedding, text, metadata)
                    values (?, cast(? as vector), ?, cast(? as json))
                    """, java.util.stream.IntStream.range(0, chunks.size()).mapToObj(index -> new Object[]{
                    UUID.randomUUID(), Arrays.toString(embeddings.get(index).vector()), chunks.get(index).text(),
                    json.writeValueAsString(chunks.get(index).metadata().toMap())
            }).toList());
            return new SeedResult(documents.size(), chunks.size(), space.id());
        });
    }
}
