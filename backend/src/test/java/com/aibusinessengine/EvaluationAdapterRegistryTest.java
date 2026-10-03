package com.aibusinessengine;

import com.aibusinessengine.evaluation.domain.EvaluationReport;
import com.aibusinessengine.evaluation.runtime.BusinessCapabilityEvaluationAdapter;
import com.aibusinessengine.evaluation.runtime.EvaluationAdapterRegistry;
import com.aibusinessengine.evaluation.runtime.EvaluationDatasetDescriptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EvaluationAdapterRegistryTest {

    @Test
    void discoversDatasetThroughGenericRuntime() {
        var adapter = new StubAdapter("demo-capability", "demo-dataset");
        var registry = new EvaluationAdapterRegistry(List.of(adapter));

        assertThat(registry.capabilities()).containsExactly("demo-capability");
        assertThat(registry.datasets()).extracting(EvaluationDatasetDescriptor::datasetKey)
                .containsExactly("demo-dataset");
        assertThat(registry.adapterForDataset("demo-dataset").capability()).isEqualTo("demo-capability");
    }

    @Test
    void rejectsUnknownDataset() {
        var registry = new EvaluationAdapterRegistry(List.of(new StubAdapter("demo", "dataset-a")));

        assertThatThrownBy(() -> registry.adapterForDataset("missing"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No evaluation adapter registered");
    }

    @Test
    void rejectsDuplicateDataset() {
        assertThatThrownBy(() -> new EvaluationAdapterRegistry(List.of(
                new StubAdapter("a", "same"),
                new StubAdapter("b", "same"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate evaluation dataset");
    }

    private record StubAdapter(String capability, String datasetKey) implements BusinessCapabilityEvaluationAdapter {
        @Override
        public List<EvaluationDatasetDescriptor> datasets() {
            return List.of(new EvaluationDatasetDescriptor(datasetKey, capability, "demo", 1));
        }

        @Override
        public boolean supports(String datasetKey) {
            return this.datasetKey.equals(datasetKey);
        }

        @Override
        public EvaluationReport run(String datasetKey) {
            return new EvaluationReport(datasetKey, capability, "1", "stub", 1, 1, 0,
                    1.0, 1.0, 1.0, 1.0, List.of(), List.of());
        }
    }
}
