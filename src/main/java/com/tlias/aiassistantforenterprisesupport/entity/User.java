package com.tlias.aiassistantforenterprisesupport.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name="user")
public class User {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false,unique=true,length=50)
    private String username;

    @Column(nullable=false,unique=true,length=50)
    private String email;

    @JsonIgnore
    @Column(nullable=false)
    private String password;

    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    @PrePersist
    public void onCreate(){
        this.createAt=LocalDateTime.now();
        this.updateAt=LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate(){
        this.updateAt=LocalDateTime.now();
    }

}
