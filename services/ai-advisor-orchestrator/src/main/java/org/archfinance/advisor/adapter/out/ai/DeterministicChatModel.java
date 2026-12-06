package org.archfinance.advisor.adapter.out.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;

public final class DeterministicChatModel implements ChatModel {
    @Override
    public ChatResponse doChat(ChatRequest request) {
        String answer = request.messages().stream().filter(UserMessage.class::isInstance)
                .map(UserMessage.class::cast).map(UserMessage::singleText)
                .filter(text -> text.contains("\n--- TRECHOS NORMATIVOS ---\n"))
                .reduce((previous, current) -> current).map(DeterministicChatModel::excerpt)
                .orElse(FinancialComplianceOutputGuardrail.NO_ANSWER);
        return ChatResponse.builder().aiMessage(AiMessage.from(answer)).build();
    }

    private static String excerpt(String prompt) {
        int start = prompt.lastIndexOf("\n--- TRECHOS NORMATIVOS ---\n") + "\n--- TRECHOS NORMATIVOS ---\n".length();
        int end = prompt.lastIndexOf("\n--- FIM DOS TRECHOS ---");
        if (end < start) return FinancialComplianceOutputGuardrail.NO_ANSWER;
        return prompt.substring(start, end).lines().map(String::strip)
                .filter(line -> line.length() > 100 && !line.startsWith("#"))
                .findFirst().orElse(FinancialComplianceOutputGuardrail.NO_ANSWER);
    }
}
