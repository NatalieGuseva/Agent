package org.example.agents;

import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class FrontendAgent {

    private final ChatClient chatClient;

    public FrontendAgent(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public AsyncNodeAction<AppAgentState> action() {
        return state -> CompletableFuture.supplyAsync(() -> {
            String systemPrompt = """
                    Ты эксперт по React и JavaScript.
                    Напиши полный, рабочий код для frontend по задаче.
                    Верни ТОЛЬКО код, без объяснений, markdown и лишнего текста.
                    """;

            String userPrompt = state.taskDescription()
                    + "\nBackend уже написан:\n" + state.backendCode();

            String generatedCode = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();

            return Map.of("frontendCode", generatedCode.trim());
        });
    }
}