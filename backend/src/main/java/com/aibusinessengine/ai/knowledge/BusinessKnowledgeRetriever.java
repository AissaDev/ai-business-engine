package com.aibusinessengine.ai.knowledge;

public interface BusinessKnowledgeRetriever {

    BusinessKnowledgeContext retrieve(String capability, String query);
}
