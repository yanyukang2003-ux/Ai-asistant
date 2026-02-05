package com.tlias.aiassistantforenterprisesupport.repository;

import com.tlias.aiassistantforenterprisesupport.entity.Ticket;
import com.tlias.aiassistantforenterprisesupport.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUser(User user);

    List<Ticket> findByStatus(String status);
}
