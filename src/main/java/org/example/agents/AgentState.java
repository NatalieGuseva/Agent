package org.example.agents;

import java.util.ArrayList;
import java.util.List;

public class AgentState {
    public List<String> messages = new ArrayList<>();  // вместо UserMessage, если не нужно
    public String taskDescription = "";
    public String backendCode = "";
    public String frontendCode = "";
    public String dbSchema = "";
}