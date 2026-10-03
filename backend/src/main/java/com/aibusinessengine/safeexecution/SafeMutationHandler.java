package com.aibusinessengine.safeexecution;

/**
 * Controlled write adapter for one business capability.
 * It persists an already validated AI decision; it is not the place for the business algorithm.
 */
public interface SafeMutationHandler {
    String capabilityName();
    int apply(String decisionJson);
}
