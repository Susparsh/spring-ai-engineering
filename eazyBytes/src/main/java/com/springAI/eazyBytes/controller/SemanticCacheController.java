package com.springAI.eazyBytes.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1")
public class SemanticCacheController {

    private ChatClient semanticChatClient;

    public SemanticCacheController(@Qualifier("semanticChatClient") ChatClient semanticChatClient) {
        this.semanticChatClient = semanticChatClient;
    }

    @RequestMapping("/openAI/openChat")
    public String semanticCache(@RequestParam("query") String query) {
        return semanticChatClient.prompt()
                .user(query)
                .call()
                .content();
    }
}

