package com.springAI.eazyBytes.config;

import com.springAI.eazyBytes.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SemanticChatClientConfig {

    @Bean("semanticChatClient")
    public ChatClient semanticChatClient(OpenAiChatModel openAIChatModel,
                                         SemanticCacheAdvisor semanticCacheAdvisor) {
        // Configure and return your ChatClient instance for semantic chat here
        return ChatClient.builder(openAIChatModel)
                .defaultAdvisors(semanticCacheAdvisor, new TokenUsageAuditAdvisor())
                .build();
    }
}
