package com.springAI.eazyBytes.service;

import com.springAI.eazyBytes.entity.HelpDeskTicket;
import com.springAI.eazyBytes.model.TicketRequest;
import com.springAI.eazyBytes.repository.HelpDeskTicketRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HelpDeskTicketService {

    private final static Logger logger = org.slf4j.LoggerFactory.getLogger(HelpDeskTicketService.class);

    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicket createHelpDeskTicket(TicketRequest ticketRequest, String username) {
        // Logic to create a help desk ticket
        HelpDeskTicket ticket = HelpDeskTicket.builder()
                .username(username)
                .issue(ticketRequest.issue())
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7)) // Example ETA
                .build();

        HelpDeskTicket savedTicket = null;
        try {
            savedTicket = helpDeskTicketRepository.save(ticket);
        } catch (Exception e) {
            logger.error("Error saving help desk ticket: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return savedTicket;
    }

    public List<HelpDeskTicket> getTicketsByUsername(String username) {
        // Logic to retrieve tickets by username
        List<HelpDeskTicket> tickets = null;
        try {
            tickets = helpDeskTicketRepository.findByUsername(username);
        } catch (Exception e) {
            logger.error("Error retrieving help desk tickets for username {}: {}", username, e.getMessage(), e);
            throw new RuntimeException(e);
        }
        return tickets;
    }
}
