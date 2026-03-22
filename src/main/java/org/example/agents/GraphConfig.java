package org.example.agents;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;

@Configuration
public class GraphConfig {

    private final BackendAgent backendAgent;
    private final FrontendAgent frontendAgent;

    public GraphConfig(BackendAgent backendAgent, FrontendAgent frontendAgent) {
        this.backendAgent = backendAgent;
        this.frontendAgent = frontendAgent;
    }

    @Bean
    public CompiledGraph<AppAgentState> agentGraph() throws Exception {
        return new StateGraph<>(AppAgentState::new)
                .addNode("backend", backendAgent.action())
                .addNode("frontend", frontendAgent.action())
                .addEdge(START, "backend")
                .addEdge("backend", "frontend")
                .addEdge("frontend", END)
                .compile();
    }
}