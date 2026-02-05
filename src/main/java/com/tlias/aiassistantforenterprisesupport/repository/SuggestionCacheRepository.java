package com.tlias.aiassistantforenterprisesupport.repository;
import com.tlias.aiassistantforenterprisesupport.entity.SuggestionCache;
import com.tlias.aiassistantforenterprisesupport.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SuggestionCacheRepository
        extends JpaRepository<SuggestionCache, Long> {

    Optional<SuggestionCache> findByTicket(Ticket ticket);
}

