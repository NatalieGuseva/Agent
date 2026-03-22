package org.example.agents;

import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class BackendAgent {

    private final ChatClient chatClient;

    public BackendAgent(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    // ✅ Правильная сигнатура для LangGraph4j 1.8.x
    public AsyncNodeAction<AppAgentState> action() {
        return state -> CompletableFuture.supplyAsync(() -> {
            String systemPrompt = """
                    Ты эксперт по Spring Boot и Java 21.
                    Напиши полный, рабочий код для backend по задаче.
                    Верни ТОЛЬКО код, без объяснений, markdown и лишнего текста.
                    """;

            String userPrompt = state.taskDescription();

            String generatedCode = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();

            return Map.of("backendCode", generatedCode.trim());
        });
    }
}