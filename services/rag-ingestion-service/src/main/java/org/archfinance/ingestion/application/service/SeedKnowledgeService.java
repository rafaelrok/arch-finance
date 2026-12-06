package org.archfinance.ingestion.application.service;

import java.util.HashSet;
import org.archfinance.ingestion.application.port.in.SeedKnowledge;
import org.archfinance.ingestion.application.port.out.KnowledgeIndex;
import org.archfinance.ingestion.application.port.out.KnowledgeSource;
import org.archfinance.ingestion.domain.SeedResult;

public record SeedKnowledgeService(KnowledgeSource source, KnowledgeIndex index) implements SeedKnowledge {
    @Override
    public SeedResult seed() {
        var documents = source.load();
        if (documents.isEmpty()) throw new IllegalStateException("The approved knowledge base is empty");
        var versions = new HashSet<String>();
        for (var document : documents) {
            if (!versions.add(document.regulation() + "/" + document.version())) {
                throw new IllegalStateException("Repeated regulation and version");
            }
        }
        return index.replace(documents);
    }
}
