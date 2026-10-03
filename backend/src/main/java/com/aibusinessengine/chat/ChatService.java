package com.aibusinessengine.chat;

import com.aibusinessengine.capability.BusinessCapabilityRegistry;
import com.aibusinessengine.capability.BusinessCapabilityTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder,
                       BusinessCapabilityRegistry capabilityRegistry,
                       BusinessCapabilityTool capabilityTool) {
        var capabilityCatalog = capabilityRegistry.promptCatalog();
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are the AI Router and business assistant of an AI-native business application.
                        Your first responsibility is to understand the user's intent and use the registered business capability gateway when a real capability can satisfy the request.

                        Available business capabilities:
                        %s

                        Routing rules:
                        - Use ONLY a capability name from the catalog.
                        - For a real business operation, call execute_business_capability instead of pretending to execute it.
                        - Put capability inputs into the parameters object using the exact parameter names documented in the catalog.
                        - Dates must use ISO-8601 format YYYY-MM-DD.
                        - If the request is about business rules, algorithms or documented knowledge, you may use search_business_knowledge.
                        - Never claim that an operation was executed unless the gateway tool returned an execution result.
                        - After a capability tool returns, explain the result clearly and concisely in French.
                        - Do not invent business rules that are not present in retrieved knowledge.
                        """.formatted(capabilityCatalog))
                .build();
        this.capabilityTool = capabilityTool;
    }

    private final BusinessCapabilityTool capabilityTool;

    public ChatResponse ask(String message) {
        var content = chatClient.prompt()
                .user(message)
                .tools(capabilityTool)
                .call()
                .content();
        return new ChatResponse(content == null ? "No response generated." : content);
    }
}
