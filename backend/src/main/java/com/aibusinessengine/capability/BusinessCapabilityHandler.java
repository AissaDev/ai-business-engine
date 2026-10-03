package com.aibusinessengine.capability;

import java.util.Map;

/**
 * Runtime implementation of one business capability.
 * The handler is an adapter/gateway into the capability execution engine,
 * not the place where the business algorithm is reimplemented in procedural code.
 */
public interface BusinessCapabilityHandler {
    String capabilityName();

    CapabilityExecutionResult execute(Map<String, String> parameters);
}
