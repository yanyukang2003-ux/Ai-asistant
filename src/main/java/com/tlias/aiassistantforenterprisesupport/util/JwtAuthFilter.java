package com.tlias.aiassistantforenterprisesupport.util;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthFilter implements Filter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String auth = req.getHeader("Authorization");

        // 1. 检查是否有 Token
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                // 2. 解析 Token (假设你 Token 里存的是 userId)
                Long userId = jwtUtil.parseUserId(token);

                // 3. 【关键一步】告诉 Spring Security 用户已登录！
                // (这里我们暂时给一个空的权限列表 Collections.emptyList())
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

                // 4. 将身份信息放入保安室 (SecurityContext)
                SecurityContextHolder.getContext().setAuthentication(authentication);

                // (可选) 为了方便 Controller 里取用，也可以保留这句
                req.setAttribute("userId", userId);

            } catch (Exception e) {
                // 如果 Token 解析失败，返回 401
                ((HttpServletResponse) response).sendError(401, "Invalid Token");
                return;
            }
        }

        // 5. 放行
        chain.doFilter(request, response);
    }
}
