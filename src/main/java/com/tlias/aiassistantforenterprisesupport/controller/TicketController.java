package com.tlias.aiassistantforenterprisesupport.controller;

import com.tlias.aiassistantforenterprisesupport.entity.Ticket;
import com.tlias.aiassistantforenterprisesupport.dto.CreateTicketRequest;
import com.tlias.aiassistantforenterprisesupport.entity.User;
import com.tlias.aiassistantforenterprisesupport.repository.UserRepository;
import com.tlias.aiassistantforenterprisesupport.service.TicketService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder; // 1. 记得导包
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    public TicketController(TicketService ticketService, UserRepository userRepository) {
        this.ticketService = ticketService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public Ticket createTicket(@RequestBody CreateTicketRequest request) {
        // 1. 獲取 Authentication 對象
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // 2. 獲取 Token 裡存的 "名字" (其實它是 ID 字符串 "2")
        String userIdStr = auth.getName();

        System.out.println("【調試】從 Token 拿到的 ID 字符串: " + userIdStr);

        // 3. 【關鍵修改】把它轉成 Long，然後查 ID，而不是查用戶名
        Long userId = Long.parseLong(userIdStr); // "2" -> 2L

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用戶 ID 不存在: " + userId));

        // 4. 創建工單
        return ticketService.createTicket(
                user.getId(),
                request.getTitle(),
                request.getContent()
        );
    }

    @GetMapping("/{id}/ai-suggestion")
    public String getAISuggestion(@PathVariable Long id) {
        return ticketService.getAISuggestion(id);
    }
}