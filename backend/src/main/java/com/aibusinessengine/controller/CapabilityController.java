package com.aibusinessengine.controller;

import com.aibusinessengine.capability.BusinessCapabilityDefinition;
import com.aibusinessengine.capability.BusinessCapabilityGateway;
import com.aibusinessengine.capability.BusinessCapabilityRegistry;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/capabilities")
public class CapabilityController {
    private final BusinessCapabilityRegistry registry;
    private final BusinessCapabilityGateway gateway;

    public CapabilityController(BusinessCapabilityRegistry registry, BusinessCapabilityGateway gateway) {
        this.registry = registry;
        this.gateway = gateway;
    }

    @GetMapping
    public List<BusinessCapabilityDefinition> list() {
        return registry.list();
    }

    @GetMapping("/{capability}")
    public BusinessCapabilityDefinition get(@PathVariable String capability) {
        return registry.definition(capability);
    }

    @PostMapping("/execute")
    public Object execute(@Valid @RequestBody CapabilityExecutionRequest request) {
        return gateway.execute(request.capability(), request.parameters());
    }

    public record CapabilityExecutionRequest(
            @NotBlank String capability,
            Map<String, String> parameters
    ) {}
}
