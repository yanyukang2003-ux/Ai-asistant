package com.tlias.aiassistantforenterprisesupport.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "suggestion_cache")
public class SuggestionCache {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Lob
    @Column(nullable = false)
    private String suggestionText;

    private LocalDateTime createdAt;

    // cache 存活時間（秒）
    private Integer ttl;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.ttl == null) {
            this.ttl = 600; // 默認 10 分鐘
        }
    }
}
