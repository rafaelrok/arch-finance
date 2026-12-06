package org.archfinance.shared.ai;

import java.text.Normalizer;
import java.util.Locale;
import java.util.List;
import java.util.regex.Pattern;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.output.Response;

public final class HashEmbeddingModel implements EmbeddingModel {
    private static final int DIMENSION = 256;
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern TOKENS = Pattern.compile("[\\p{L}\\p{N}]+");

    @Override
    public Response<List<Embedding>> embedAll(List<TextSegment> segments) {
        return Response.from(segments.stream()
                .map(segment -> vectorize(segment.text())).toList());
    }

    @Override
    public int dimension() {
        return DIMENSION;
    }

    private Embedding vectorize(String text) {
        float[] vector = new float[DIMENSION];
        String normalized = MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
                .replaceAll("").toLowerCase(Locale.ROOT);
        TOKENS.matcher(normalized).results().filter(token -> token.group().length() > 2)
                .forEach(token -> vector[Math.floorMod(token.group().hashCode(), DIMENSION)]++);
        double sumSquares = 0;
        for (float value : vector) sumSquares += value * value;
        if (sumSquares == 0) vector[0] = 1;
        else {
            float norm = (float) Math.sqrt(sumSquares);
            for (int index = 0; index < vector.length; index++) vector[index] /= norm;
        }
        return Embedding.from(vector);
    }
}
