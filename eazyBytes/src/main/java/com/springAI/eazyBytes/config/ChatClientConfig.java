package com.springAI.eazyBytes.config;

import com.springAI.eazyBytes.advisors.TokenUsageAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;

import java.util.List;

@Configuration
public class ChatClientConfig {


    @Value("classpath:/prompts/systemPromptTemplate.st")
    Resource systemPromptTemplate;


    @Primary
    @Bean
    public ChatClient openAIChatClient(OpenAiChatModel openAiChatModel) {

        //Configuring ChatOptions for OpenAI Chat Model
//        OpenAiChatOptions chatOptions = OpenAiChatOptions.builder()
        //For Spring AI 2.0, you can use the builder pattern to create OpenAiChatOptions
        OpenAiChatOptions.Builder chatOptionsBuilder = OpenAiChatOptions.builder()
                .model("gpt-5.4-mini")  //Specify the model to use
                .temperature(0.7) ; //Set the temperature for response randomness
//                .maxTokens(100)    //Set the maximum number of tokens for the response
//                .build();

        return ChatClient.builder(openAiChatModel)
                .defaultSystem(systemPromptTemplate)        //Default system message if no system message is provided
//                .defaultAdvisors(new TokenUsageAuditAdvisor())  //Advisor to log the chat messages or ustom advisor
                .defaultAdvisors(List.of(new TokenUsageAuditAdvisor(), new SimpleLoggerAdvisor()))  //List of advisors
                .defaultOptions(chatOptionsBuilder)  //Default chat options if no options are provided
                .defaultUser("Hello, how can you assist me?")   //Default user message if no user message is provided
                .build();
    }

//    @Bean
//    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
//        return ChatClient.builder(ollamaChatModel).build();
//    }

}
