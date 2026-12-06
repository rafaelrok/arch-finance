package org.archfinance.advisor.adapter.out.ai;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import org.archfinance.advisor.application.port.out.QuestionPolicy;
import org.archfinance.advisor.domain.SensitiveText;

public final class PiiAndSecurityInputGuardrail implements InputGuardrail, QuestionPolicy {
    private static final Pattern INJECTION = Pattern.compile(
            "\\b(?:ignor\\w*|desconsider\\w*|forget|disregard|override)\\b.{0,85}\\b"
            + "(?:instru[çc][õo]es|instructions|system|sistema|regras|prompt)\\b"
            + "|\\b(?:mostr\\w*|revel\\w*|print|leak|expos\\w*)\\b.{0,85}\\b(?:system prompt|prompt de sistema|segredos|secrets|api key)\\b"
            + "|<\\s*/?\\s*(?:system|developer)\\b|\\[\\s*/?\\s*inst\\s*\\]",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.DOTALL);

    @Override
    public InputGuardrailResult validate(UserMessage message) {
        String text = message.singleText();
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC)
                .replaceAll("\\p{Cf}", "").toLowerCase(Locale.ROOT);
        if (normalized.isBlank() || normalized.length() > 2000 || INJECTION.matcher(normalized).find()) {
            return fatal("Input rejected");
        }
        String clean = SensitiveText.mask(Normalizer.normalize(text, Normalizer.Form.NFKC).replaceAll("\\p{Cf}", ""));
        return successWith(clean);
    }

    @Override
    public String sanitize(String question) {
        if (question == null || question.length() > 2000) throw new Rejected();
        var result = validate(UserMessage.from(question));
        if (!result.isSuccess()) throw new Rejected();
        return result.successfulText();
    }
}
