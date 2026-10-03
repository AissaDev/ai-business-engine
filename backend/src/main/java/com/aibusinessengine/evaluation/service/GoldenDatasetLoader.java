package com.aibusinessengine.evaluation.service;

import com.aibusinessengine.evaluation.domain.GoldenReconciliationDataset;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class GoldenDatasetLoader {
    private final ObjectMapper objectMapper;

    public GoldenDatasetLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public GoldenReconciliationDataset load(String datasetKey) {
        String resource = "evaluation/" + datasetKey + ".json";
        try (var input = new ClassPathResource(resource).getInputStream()) {
            return objectMapper.readValue(input, GoldenReconciliationDataset.class);
        } catch (IOException e) {
            throw new IllegalArgumentException("Evaluation dataset not found or invalid: " + datasetKey, e);
        }
    }
}
