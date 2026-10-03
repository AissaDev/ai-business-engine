package com.aibusinessengine.evaluation.runtime;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class EvaluationAdapterRegistry {
    private final Map<String, BusinessCapabilityEvaluationAdapter> byCapability;
    private final Map<String, BusinessCapabilityEvaluationAdapter> byDataset;
    private final List<EvaluationDatasetDescriptor> datasets;

    public EvaluationAdapterRegistry(List<BusinessCapabilityEvaluationAdapter> adapters) {
        this.byCapability = new LinkedHashMap<>();
        this.byDataset = new LinkedHashMap<>();

        var descriptors = new java.util.ArrayList<EvaluationDatasetDescriptor>();
        for (var adapter : adapters) {
            var previousCapability = byCapability.put(adapter.capability(), adapter);
            if (previousCapability != null) {
                throw new IllegalStateException("Duplicate evaluation adapter for capability: " + adapter.capability());
            }
            for (var dataset : adapter.datasets()) {
                var previousDataset = byDataset.put(dataset.datasetKey(), adapter);
                if (previousDataset != null) {
                    throw new IllegalStateException("Duplicate evaluation dataset: " + dataset.datasetKey());
                }
                descriptors.add(dataset);
            }
        }
        this.datasets = descriptors.stream()
                .sorted(Comparator.comparing(EvaluationDatasetDescriptor::datasetKey))
                .toList();
    }


    public BusinessCapabilityEvaluationAdapter adapterForDataset(String datasetKey) {
        var adapter = byDataset.get(datasetKey);
        if (adapter == null || !adapter.supports(datasetKey)) {
            throw new IllegalArgumentException("No evaluation adapter registered for dataset: " + datasetKey);
        }
        return adapter;
    }

    public List<EvaluationDatasetDescriptor> datasets() {
        return datasets;
    }

    public List<String> capabilities() {
        return byCapability.keySet().stream().sorted().toList();
    }

}
