package com.tlias.aiassistantforenterprisesupport.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins="http://localhost:5173")
public class TestController {

    @GetMapping("/hello")
    public String hello() {
        return "🎉 恭喜！Token 验证成功，你看到了受保护的数据！";
    }

    @GetMapping("/me")
    public String whoAmI() {
        // 從 SecurityContext 獲取當前登錄用戶的身份
        // 因為我們在 Filter 裡存的是 userId (Long)，所以這裡取出來的也是 Long
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return "當前登錄的用戶 ID 是: " + principal;
    }
}