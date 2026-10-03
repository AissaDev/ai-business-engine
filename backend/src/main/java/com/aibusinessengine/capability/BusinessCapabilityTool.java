package com.aibusinessengine.capability;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class BusinessCapabilityTool {
    private final BusinessCapabilityGateway gateway;
    private final ObjectMapper objectMapper;

    public BusinessCapabilityTool(BusinessCapabilityGateway gateway, ObjectMapper objectMapper) {
        this.gateway = gateway;
        this.objectMapper = objectMapper;
    }

    @Tool(
            name = "execute_business_capability",
            description = "Execute one of the business capabilities listed in the system instructions. Use this gateway for real business operations. The gateway validates the capability name and dispatches to the corresponding AI-native capability handler. Do not invent capability names."
    )
    public String executeBusinessCapability(
            @ToolParam(description = "Exact capability name from the available capability catalog") String capability,
            @ToolParam(description = "Capability parameters as a simple key/value object. Omit parameters that are not applicable.", required = false) Map<String, String> parameters) {
        try {
            var result = gateway.execute(capability, parameters == null ? Map.of() : parameters);
            return objectMapper.writeValueAsString(result);
        } catch (RuntimeException e) {
            throw e;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize capability execution result", e);
        }
    }
}
