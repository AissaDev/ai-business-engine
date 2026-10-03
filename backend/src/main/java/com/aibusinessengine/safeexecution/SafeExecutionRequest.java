package com.aibusinessengine.safeexecution;

import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Map;

public record SafeExecutionRequest(
        @NotBlank String capability,
        Map<String, String> parameters,
        @NotBlank String requestedBy,
        List<String> roles,
        boolean writeRequested,
        @NotBlank String idempotencyKey
) {
    public SafeExecutionRequest {
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
        roles = roles == null ? List.of() : List.copyOf(roles);
    }
}
