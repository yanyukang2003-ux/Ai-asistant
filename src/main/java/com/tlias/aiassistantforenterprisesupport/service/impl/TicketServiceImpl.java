package com.tlias.aiassistantforenterprisesupport.service.impl;

import com.tlias.aiassistantforenterprisesupport.entity.SuggestionCache;
import com.tlias.aiassistantforenterprisesupport.entity.Ticket;
import com.tlias.aiassistantforenterprisesupport.entity.User;
import com.tlias.aiassistantforenterprisesupport.repository.SuggestionCacheRepository;
import com.tlias.aiassistantforenterprisesupport.repository.TicketRepository;
import com.tlias.aiassistantforenterprisesupport.repository.UserRepository;
import com.tlias.aiassistantforenterprisesupport.service.AIClientService;
import com.tlias.aiassistantforenterprisesupport.service.TicketService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final SuggestionCacheRepository suggestionCacheRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final AIClientService aiClientService;

    public TicketServiceImpl(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            SuggestionCacheRepository suggestionCacheRepository,
            StringRedisTemplate stringRedisTemplate,
            AIClientService aiClientService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.suggestionCacheRepository = suggestionCacheRepository;
        this.stringRedisTemplate = stringRedisTemplate;
        this.aiClientService = aiClientService;
    }

    @Override
    @Transactional
    public Ticket createTicket(Long userId, String title, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setContent(content);
        ticket.setStatus("OPEN");
        ticket.setUser(user);

        return ticketRepository.save(ticket);
    }

    @Override
    public String getAISuggestion(Long ticketId) {
        System.out.println("👉 [Step 1] 開始處理工單 ID: " + ticketId);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

        String redisKey = "ai:suggestion:ticket:" + ticketId;

        // 🚑【緊急修復步驟】: 如果你還在調試，取消下面這一行的註釋，運行一次後再註釋掉。
        // 這會強制刪除 Redis 裡的舊數據，讓代碼有機會重新調 AI。
        // stringRedisTemplate.delete(redisKey);

        // ==========================================
        // 🛡️ 安全區域 1：Redis 讀取 (增加 "髒數據" 過濾)
        // ==========================================
        try {
            System.out.println("👉 [Step 2] 正在查詢 Redis...");
            String cached = stringRedisTemplate.opsForValue().get(redisKey);

            // 🔥【關鍵修改】檢查緩存的內容是否是 "報錯信息"
            // 如果緩存不爲空，且不包含 "Error" 或 "unavailable" 這種關鍵字，才直接返回
            if (cached != null && !cached.startsWith("AI service is temporarily unavailable")) {
                System.out.println("✅ [Hit] Redis 命中有效緩存！");
                return cached;
            } else if (cached != null) {
                System.out.println("♻️ [Expired] 發現 Redis 裡是髒數據 (報錯信息)，準備重新調用 AI...");
                // 順手把髒數據刪了
                stringRedisTemplate.delete(redisKey);
            } else {
                System.out.println("👉 [Step 2.1] Redis 未命中，準備調用 AI");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Redis 讀取失敗 (不影響主流程): " + e.getMessage());
        }

        // ==========================================
        // 🛡️ 安全區域 2：AI 調用與寫入
        // ==========================================
        try {
            System.out.println("👉 [Step 3] 正在調用 AI Service (可能需要幾秒)...");

            // 2️⃣ 調 AI
            String aiResult = aiClientService.generateSuggestion(ticket.getContent());
            System.out.println("✅ [Success] AI 響應成功！長度: " + aiResult.length());

            // 🔥【關鍵修改】寫入 Redis 前再次檢查
            // 只有當結果看起來正常 (不是報錯信息) 時，才寫入緩存
            if (aiResult != null && !aiResult.startsWith("AI service is temporarily unavailable")) {
                try {
                    stringRedisTemplate.opsForValue().set(redisKey, aiResult, Duration.ofMinutes(10));
                    System.out.println("👉 [Step 4] 寫入 Redis 成功");
                } catch (Exception ex) {
                    System.err.println("⚠️ Redis 寫入失敗: " + ex.getMessage());
                }

                // 4️⃣ DB 持久化 (通常也只存正確的)
                try {
                    SuggestionCache cache = new SuggestionCache();
                    cache.setTicket(ticket);
                    cache.setSuggestionText(aiResult);
                    cache.setTtl(600);
                    suggestionCacheRepository.save(cache);
                    System.out.println("👉 [Step 5] 寫入 DB 成功");
                } catch (Exception ex) {
                    System.err.println("⚠️ DB 寫入失敗: " + ex.getMessage());
                }
            } else {
                System.out.println("⚠️ AI 返回了異常信息，跳過緩存寫入。");
            }

            return aiResult;

        } catch (Exception e) {
            System.err.println("❌ [Error] AI 服務調用失敗！詳情如下：");
            e.printStackTrace();
            // 5️⃣ fallback
            return "AI service is temporarily unavailable. Error: " + e.getMessage();
        }
    }

}
