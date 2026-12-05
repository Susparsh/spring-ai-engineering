package com.springAI.eazyBytes.controller;

import com.springAI.eazyBytes.tools.HelpDeskTools;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/helpdesk")
public class HelpDeskController {

    private final ChatClient helpDeskChatClient;
    private final HelpDeskTools helpDeskTools;

public HelpDeskController(@Qualifier("helpDeskChatClient") ChatClient helpDeskChatClient,
                          HelpDeskTools helpDeskTools) {
        this.helpDeskChatClient = helpDeskChatClient;
        this.helpDeskTools = helpDeskTools;
    }

    @GetMapping("/chat")
    public String chat(@RequestHeader("username") String username,
                       @RequestHeader("conversationId") String conversationId,
                       @RequestParam("query") String query) {
        return helpDeskChatClient.prompt()
                .advisors(advisorSpec -> advisorSpec.param("conversationId", conversationId))
                .tools(helpDeskTools)
                .toolContext(Map.of("username", username, "conversationId", conversationId))
                .user(query)
                .call().content();
    }
}
