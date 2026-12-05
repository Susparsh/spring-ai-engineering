package com.springAI.eazyBytes.advisors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;

//Custom CallAdvisor to log token usage for each call to the LLM.
// This can be useful for monitoring and auditing purposes.
public class TokenUsageAuditAdvisor implements CallAdvisor {

    private static final Logger logger = LoggerFactory.getLogger(TokenUsageAuditAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);
        ChatResponse chatResponse = chatClientResponse.chatResponse();
        if(chatResponse!=null && chatResponse.getMetadata() != null ){
            Usage usage = chatResponse.getMetadata().getUsage();
            if(usage != null){
                logger.info("Token usage for this call: {}", usage.getTotalTokens());
            } else {
                logger.warn("Token usage information is not available in the response metadata.");
            }
        } else {
            logger.warn("Token usage information is not available in the response metadata.");
        }
        return chatClientResponse;
    }

    @Override
    public String getName() {
        return "TokenUsageAuditAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;       //Higher the number, higher the preference - default order is 0
    }
}
