package com.springAI.eazyBytes.tools;

import com.springAI.eazyBytes.entity.HelpDeskTicket;
import com.springAI.eazyBytes.model.TicketRequest;
import com.springAI.eazyBytes.repository.HelpDeskTicketRepository;
import com.springAI.eazyBytes.service.HelpDeskTicketService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class HelpDeskTools {

    private static final Logger logger = LoggerFactory.getLogger(HelpDeskTools.class);

    private final HelpDeskTicketService helpDeskTicketService;
    private final HelpDeskTicketRepository helpDeskTicketRepository;

    @Tool(
            name = "createTicket",
            description = "Create a new help desk ticket with the provided username and issue description."
    )
    public String createTicket(
            @ToolParam(description = "Details to create a Support Ticket") TicketRequest ticketRequest,
            ToolContext toolContext) {

        try {

            //Using toolContext to get the username
            //ToolContext is a context object that can be used to get the username of the user who is making the request.
            String username = toolContext.getContext().get("username").toString();
            HelpDeskTicket ticket = helpDeskTicketService
                    .createHelpDeskTicket(ticketRequest, username);
            return "Ticket - #" + ticket.getId()+ " created successfully for user: " + username;
        } catch (Exception e) {
            logger.error("Error creating help desk ticket: {}", e.getMessage(), e);
            return "Error creating ticket: " + e.getMessage();
        }
    }


    @Tool(
            name = "getTicketsByUsername",
            description = "Retrieve all help desk tickets for the specified username."
    )
    public List<HelpDeskTicket> getTicketsByUsername(ToolContext toolContext) {
        String username = toolContext.getContext().get("username").toString();
        try {
            return helpDeskTicketRepository.findByUsername(username);
        } catch (Exception e) {
            logger.error("Error retrieving help desk tickets for username {}: {}", username, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

}
