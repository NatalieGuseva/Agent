package org.example.agents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bsc.langgraph4j.CompiledGraph;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private static final Logger log = LoggerFactory.getLogger(AgentController.class);
    private final CompiledGraph<AppAgentState> graph;
    private final Map<String, Map<String, String>> results = new ConcurrentHashMap<>();

    // Папка куда сохраняем файлы
    private static final String OUTPUT_DIR = "C:/Users/PC/Desktop/generated/";

    public AgentController(CompiledGraph<AppAgentState> graph) {
        this.graph = graph;
    }

    @PostMapping("/run")
    public Map<String, String> run(@RequestBody Map<String, String> request) {
        String jobId = UUID.randomUUID().toString();
        String task = request.get("task");

        log.info("=== Запрос получен, jobId: {}, задача: {}", jobId, task);
        results.put(jobId, Map.of("status", "running"));

        CompletableFuture.runAsync(() -> {
            try {
                var result = graph.invoke(Map.of("taskDescription", task));
                result.ifPresent(state -> {
                    try {
                        Path outputDir = Path.of(OUTPUT_DIR);
                        Files.createDirectories(outputDir);

                        // Сохраняем backend
                        Path backendFile = outputDir.resolve("Backend.java");
                        Files.writeString(backendFile, state.backendCode());
                        log.info("=== Backend сохранён: {}", backendFile);

                        // Сохраняем frontend
                        Path frontendFile = outputDir.resolve("App.jsx");
                        Files.writeString(frontendFile, state.frontendCode());
                        log.info("=== Frontend сохранён: {}", frontendFile);

                        log.info("=== Готово! jobId: {} → папка: {}", jobId, OUTPUT_DIR);

                        results.put(jobId, Map.of(
                                "status", "done",
                                "backendFile", backendFile.toString(),
                                "frontendFile", frontendFile.toString()
                        ));

                    } catch (IOException e) {
                        log.error("=== Ошибка записи файлов: {}", e.getMessage());
                        results.put(jobId, Map.of("status", "error", "message", e.getMessage()));
                    }
                });
            } catch (Exception e) {
                log.error("=== Ошибка графа: {}", e.getMessage());
                results.put(jobId, Map.of("status", "error", "message", e.getMessage()));
            }
        });

        return Map.of("jobId", jobId, "status", "running");
    }

    @GetMapping("/result/{jobId}")
    public Map<String, String> result(@PathVariable String jobId) {
        return results.getOrDefault(jobId, Map.of("status", "not found"));
    }
}
