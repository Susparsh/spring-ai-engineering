package com.springAI.eazyBytes.config;

import com.springAI.eazyBytes.advisors.TokenUsageAuditAdvisor;
import com.springAI.eazyBytes.tools.HelpDeskTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class HelpDeskChatClientConfig {


    @Value("classpath:/prompts/helpDeskSystemPromptTemplate.st")
    Resource helpDeskKnowledgeBaseResource;


    @Bean("helpDeskChatClient")
    public ChatClient helpDeskChatClient(OpenAiChatModel openAIChatModel,
                                         ChatMemory chatMemory){
//                                         ,HelpDeskTools helpDeskTools) {
        // Configure and return your ChatClient instance for help desk chat here
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor tokenUsageAuditAdvisor = new TokenUsageAuditAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        return ChatClient.builder(openAIChatModel)
                .defaultAdvisors(loggerAdvisor, tokenUsageAuditAdvisor)
                .defaultSystem(helpDeskKnowledgeBaseResource)
//                .defaultTools(helpDeskTools)
                .build();
    }
}
