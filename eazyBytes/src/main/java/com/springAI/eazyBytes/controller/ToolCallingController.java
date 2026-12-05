package com.springAI.eazyBytes.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api/v1/toolCalling")
public class ToolCallingController {

    private ChatClient toolCallingChatClient;

    public ToolCallingController(@Qualifier("toolCallingChatClient") ChatClient toolCallingChatClient) {
        this.toolCallingChatClient = toolCallingChatClient;
    }

    @GetMapping("/localTimeForZone")
    public ResponseEntity<String> getLocalTimeForZone(@RequestParam("query") String query,
                                                      @RequestParam("conversationId") String conversationId) {
        // Logic to call the tool goes here

        String response = toolCallingChatClient.prompt()
                .advisors(advisorSpec ->
                        advisorSpec.param(CONVERSATION_ID, conversationId))
                .user(query)
                .call()
                .content();
        return ResponseEntity.ok(response);
    }
}
