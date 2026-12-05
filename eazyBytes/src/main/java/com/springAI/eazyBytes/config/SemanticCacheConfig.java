package com.springAI.eazyBytes.config;

import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.ai.vectorstore.redis.cache.semantic.DefaultSemanticCache;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SemanticCacheConfig {

    @Bean("semanticCacheVectorStore")
    public VectorStore semanticCacheVectorStore(QdrantClient qdrantClient, EmbeddingModel embeddingModel) {
        // Configure and return your VectorStore implementation for semantic caching here
        // For example, you can use an in-memory vector store or a persistent one based on your requirements
       // Replace with your actual VectorStore implementation
        return QdrantVectorStore.builder(qdrantClient, embeddingModel)
                .collectionName("semantic_cache_collection") // Specify the collection name for semantic caching
                .initializeSchema(true) // Initialize the schema if it doesn't exist
                .build();
    }


    @Bean
    SemanticCache semanticCache(@Qualifier("semanticCacheVectorStore") VectorStore semanticCacheVectorStore, EmbeddingModel embeddingModel) {
        return DefaultSemanticCache.builder()
                .embeddingModel(embeddingModel)
                .vectorStore(semanticCacheVectorStore)
                .similarityThreshold(0.8)
                .build();
    }

    @Bean
    public SemanticCacheAdvisor semanticCacheAdvisor(SemanticCache semanticCache) {
        return SemanticCacheAdvisor.builder()
                .cache(semanticCache)
                .build();// Pass the semantic cache bean;
    }
}
