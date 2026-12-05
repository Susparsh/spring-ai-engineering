package com.springAI.eazyBytes.config;

import com.springAI.eazyBytes.advisors.TokenUsageAuditAdvisor;
import com.springAI.eazyBytes.tools.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolCallingChatConfig {


    @Bean("toolCallingChatClient")
    public ChatClient toolCallingChatClient(OpenAiChatModel openAPIChatModel,
                                            ChatMemory chatMemory,
                                            TimeTools timeTools) {
        // Configure and return your ChatClient instance for tool calling here
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor tokenUsageAuditAdvisor = new TokenUsageAuditAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        return ChatClient.builder(openAPIChatModel)
                .defaultAdvisors(loggerAdvisor, tokenUsageAuditAdvisor, memoryAdvisor)
                .defaultTools(timeTools)  // Assuming TimeTools implements the necessary interface for tools
                .build();
    }


}
