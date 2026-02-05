package com.tlias.aiassistantforenterprisesupport.service;

import com.tlias.aiassistantforenterprisesupport.entity.Ticket;

public interface TicketService {

    Ticket createTicket(Long userId, String title, String content);

    String getAISuggestion(Long ticketId);
}
