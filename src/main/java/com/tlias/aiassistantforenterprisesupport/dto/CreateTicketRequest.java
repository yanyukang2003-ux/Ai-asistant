package com.tlias.aiassistantforenterprisesupport.dto;

import lombok.Data;

@Data
public class CreateTicketRequest {

    private String title;
    private String content;

    // getter / setter
}
