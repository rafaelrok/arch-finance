package org.archfinance.advisor.adapter.out.ai;

import java.text.Normalizer;
import java.util.regex.Pattern;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;
import org.archfinance.advisor.domain.SensitiveText;

public final class FinancialComplianceOutputGuardrail implements OutputGuardrail {
    public static final String DISCLAIMER = "Conteúdo informativo e educacional. "
            + "Não constitui recomendação de investimento. Consulte as fontes oficiais e sua instituição.";
    public static final String NO_ANSWER = "Não foi possível gerar uma explicação fundamentada.";
    private static final Pattern PROMISE = Pattern.compile(
            "\\b(?:rentabilidade|rendimentos?|retorno|lucros?|ganhos?|rendimento|returns?|profits?)\\b.{0,55}"
            + "\\b(?:garantid\\w*|assegurad\\w*|garant\\w*|cert\\w*|guaranteed|sem risco|risk.free)\\b"
            + "|\\b(?:garantim\\w*|garantid\\w*|guarantee\\w*|assegur\\w*)\\b.{0,80}"
            + "\\b(?:rentabilidade|rendimentos?|lucros?|ganhos?|retorno|returns?|profits?)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.DOTALL);

    @Override
    public OutputGuardrailResult validate(AiMessage message) {
        if (message.text() == null || message.text().isBlank() || message.hasToolExecutionRequests()) {
            return fatal("Output empty or unexpected");
        }
        String text = Normalizer.normalize(message.text(), Normalizer.Form.NFKC).replaceAll("\\p{Cf}", "");
        if (PROMISE.matcher(text).find()) {
            return reprompt("Unsupported return claim",
                    "Reformule em português usando apenas a base. Elimine qualquer promessa ou projeção de retorno.");
        }
        return successWith(SensitiveText.mask(text.strip()) + "\n\n" + DISCLAIMER);
    }

    public String fallback() {
        return NO_ANSWER + "\n\n" + DISCLAIMER;
    }
}
