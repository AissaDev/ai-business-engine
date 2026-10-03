package com.aibusinessengine.capability;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class BusinessCapabilityGateway {
    private final BusinessCapabilityRegistry registry;

    public BusinessCapabilityGateway(BusinessCapabilityRegistry registry) {
        this.registry = registry;
    }

    public CapabilityExecutionResult execute(String capability, Map<String, String> parameters) {
        return registry.execute(capability, parameters == null ? Map.of() : parameters);
    }
}
