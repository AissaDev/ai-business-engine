package com.aibusinessengine;

import com.aibusinessengine.capability.BusinessCapabilityHandler;
import com.aibusinessengine.capability.BusinessCapabilityRegistry;
import com.aibusinessengine.capability.CapabilityExecutionResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessCapabilityRegistryTest {

    @Test
    void registryListsAndDispatchesCapabilitiesWithoutBusinessAlgorithmInTheRegistry() {
        BusinessCapabilityHandler reconciliation = new StubHandler("build_bank_reconciliation");
        BusinessCapabilityHandler knowledge = new StubHandler("search_business_knowledge");
        BusinessCapabilityRegistry registry = new BusinessCapabilityRegistry(List.of(reconciliation, knowledge));

        assertThat(registry.list()).extracting("name")
                .containsExactly("build_bank_reconciliation", "search_business_knowledge");

        var result = registry.execute("build_bank_reconciliation", Map.of("from", "2026-09-01"));

        assertThat(result.capability()).isEqualTo("build_bank_reconciliation");
        assertThat(result.summary()).contains("stub");
    }

    @Test
    void unknownCapabilityIsRejected() {
        BusinessCapabilityRegistry registry = new BusinessCapabilityRegistry(List.of(
                new StubHandler("build_bank_reconciliation"),
                new StubHandler("search_business_knowledge")
        ));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> registry.execute("does_not_exist", Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown business capability");
    }

    private static final class StubHandler implements BusinessCapabilityHandler {
        private final String name;

        private StubHandler(String name) {
            this.name = name;
        }

        @Override
        public String capabilityName() {
            return name;
        }

        @Override
        public CapabilityExecutionResult execute(Map<String, String> parameters) {
            return new CapabilityExecutionResult("stub-id", name, "stub execution", parameters, List.of());
        }
    }
}
