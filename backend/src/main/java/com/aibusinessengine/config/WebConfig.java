package com.aibusinessengine.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final String allowedOrigins;

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper()
                .findAndRegisterModules()
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * The default profile uses classpath knowledge and does not perform vector
     * search. The RAG profile wires the actual Ollama embedding model.
     */
    @Bean
    @org.springframework.context.annotation.Profile("!rag")
    public EmbeddingModel defaultProfileEmbeddingModel() {
        return new EmbeddingModel() {
            @Override
            public float[] embed(org.springframework.ai.document.Document document) {
                throw new UnsupportedOperationException("Embeddings require the rag profile");
            }

            @Override
            public java.util.List<float[]> embed(java.util.List<String> texts) {
                throw new UnsupportedOperationException("Embeddings require the rag profile");
            }

            @Override
            public org.springframework.ai.embedding.EmbeddingResponse call(
                    org.springframework.ai.embedding.EmbeddingRequest request) {
                throw new UnsupportedOperationException("Embeddings require the rag profile");
            }

            @Override
            public int dimensions() {
                return 0;
            }
        };
    }

    public WebConfig(@Value("${app.cors.allowed-origins}") String allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins.split(","))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
