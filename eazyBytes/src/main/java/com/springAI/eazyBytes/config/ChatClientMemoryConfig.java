package com.springAI.eazyBytes.config;

import com.springAI.eazyBytes.advisors.TokenUsageAuditAdvisor;
import com.springAI.eazyBytes.rag.PIIMaskingDocumentPostProcessor;


import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientMemoryConfig {

    //Customising ChatMemory to set maxMessages to 10 (for chatMemory i.e. history of chat) and using JDBC repository for persistence
    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        // Create an in-memory chat memory repository
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository) // Use the JDBC repository for persistence
                .maxMessages(10) // Set the maximum number of messages to retain in memory
                .build();
    }




    @Bean("memoryChatClient")
    public ChatClient memoryChatClient(
            OpenAiChatModel openAiChatModel, ChatMemory chatMemory,
            RetrievalAugmentationAdvisor retrievalAugmentationAdvisor, SemanticCacheAdvisor semanticCacheAdvisor) {
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        TokenUsageAuditAdvisor tokenUsageAuditAdvisor = new TokenUsageAuditAdvisor();
        // Create a MessageChatMemoryAdvisor using the provided ChatMemory
        // This advisor will handle the chat memory for the ChatClient
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        // Configure and return your ChatClient instance for chatMemory here
        return ChatClient.builder(openAiChatModel)
                .defaultAdvisors(memoryAdvisor, loggerAdvisor,
                        tokenUsageAuditAdvisor, retrievalAugmentationAdvisor, semanticCacheAdvisor)
                .build();
    }


    // Configuring RetrievalAugmentationAdvisor to use VectorStoreDocumentRetriever for
    // document retrieval
    // Simplifying RAG by using RetrievalAugmentationAdvisor to handle document retrieval
    // and augmentation for the chat client

    //For RAG with pre retrieval, following transformers can be leveraged (eg)
    //CompressionQueryTransformer, RelevanceQueryTransformer, etc. to transform the query before retrieval
    //RewriteQueryTransformer can be used to rewrite the query based on the retrieved documents before passing it to the LLM for response generation
    //TranslationQueryTransformer can be used to translate the query to a different language before retrieval and response generation


    //Post retrieval transformers/processors can also be used to transform the retrieved documents before passing them to the LLM for response generation
    //Like sensitive data redaction, summarization, etc. can be done on the retrieved documents before passing them to the LLM for response generation
    //using PostRetrievalTransformer interface to implement custom post retrieval transformers

    @Bean
    RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStore vectorStore,
                                                              ChatModel openAIChatModel,
                                                              PIIMaskingDocumentPostProcessor piiMaskingDocumentPostProcessor) {
        return RetrievalAugmentationAdvisor.builder()
                // Query transformer call LLM to translate the query to a target language
                // before retrieval and response generation
                .queryTransformers(TranslationQueryTransformer.builder()
                        .chatClientBuilder(ChatClient.builder(openAIChatModel).clone())
                        .targetLanguage("english")
                        .build()) // You can add query transformers here if needed
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .topK(3)
                        .similarityThreshold(0.5).build())
                .documentPostProcessors(piiMaskingDocumentPostProcessor) // You can add document post-processors here if needed
                .build();
    }

}
