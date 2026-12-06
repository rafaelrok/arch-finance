package org.archfinance.ingestion.adapter.out.files;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import org.archfinance.ingestion.application.port.out.KnowledgeSource;
import org.archfinance.ingestion.domain.Regulation;

public record MarkdownKnowledgeSource(Path directory) implements KnowledgeSource {
    private static final Set<String> METADATA = Set.of("domain", "regulation", "version", "status", "category",
            "effective_date", "source");

    @Override
    public List<Regulation> load() {
        try (var files = Files.list(directory)) {
            return files.filter(path -> path.toString().endsWith(".md"))
                    .filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
                    .sorted().map(MarkdownKnowledgeSource::parse).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Regulation parse(Path file) {
        try {
            if (Files.size(file) > 256_000) throw new IllegalArgumentException("Document exceeds the seed size limit");
            String markdown = Files.readString(file).replace("\r\n", "\n");
            String[] sections = markdown.split("(?m)^---\\n", 3);
            if (sections.length != 3 || !sections[0].isEmpty()) {
                throw new IllegalArgumentException("Expected Markdown front matter");
            }
            var metadata = new HashMap<String, String>();
            sections[1].lines().forEach(line -> {
                String[] pair = line.split(": ", 2);
                if (pair.length != 2 || metadata.putIfAbsent(pair[0], pair[1].strip()) != null) {
                    throw new IllegalArgumentException("Invalid or repeated metadata");
                }
            });
            if (!metadata.keySet().equals(METADATA) || !"OPEN_FINANCE".equals(metadata.get("domain"))) {
                throw new IllegalArgumentException("Unsupported normative metadata");
            }
            return new Regulation(metadata.get("regulation"), metadata.get("version"),
                    Regulation.Status.valueOf(metadata.get("status")), metadata.get("category"),
                    LocalDate.parse(metadata.get("effective_date")), URI.create(metadata.get("source")), sections[2].strip());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
