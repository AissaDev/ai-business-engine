package com.aibusinessengine.safeexecution;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class SafeMutationRegistry {
    private final Map<String, SafeMutationHandler> handlers = new LinkedHashMap<>();

    public SafeMutationRegistry(List<SafeMutationHandler> availableHandlers) {
        availableHandlers.forEach(handler -> handlers.put(handler.capabilityName(), handler));
    }

    public int apply(String capability, String decisionJson) {
        var handler = handlers.get(capability);
        if (handler == null) {
            throw new IllegalStateException("No safe mutation handler registered for capability: " + capability);
        }
        return handler.apply(decisionJson);
    }

    public List<String> capabilities() {
        return List.copyOf(handlers.keySet());
    }
}
