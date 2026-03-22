package org.example.agents;

import org.bsc.langgraph4j.state.AgentState;
import java.util.Map;
import java.util.Optional;

public class AppAgentState extends AgentState {

    public AppAgentState(Map<String, Object> initData) {
        super(initData);
    }

    public String taskDescription() {
        return this.<String>value("taskDescription").orElse("");
    }

    public String backendCode() {
        return this.<String>value("backendCode").orElse("");
    }

    public String frontendCode() {
        return this.<String>value("frontendCode").orElse("");
    }
}