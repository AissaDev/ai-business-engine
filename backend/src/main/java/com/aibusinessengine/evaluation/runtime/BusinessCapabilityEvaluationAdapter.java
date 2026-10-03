package com.aibusinessengine.evaluation.runtime;

import com.aibusinessengine.evaluation.domain.EvaluationReport;

import java.util.List;

/**
 * Capability-specific evaluation contract.
 *
 * The runtime remains generic; the adapter owns the business-specific
 * fixture loading, execution and scoring semantics.
 */
public interface BusinessCapabilityEvaluationAdapter {
    String capability();

    List<EvaluationDatasetDescriptor> datasets();

    boolean supports(String datasetKey);

    EvaluationReport run(String datasetKey);
}
