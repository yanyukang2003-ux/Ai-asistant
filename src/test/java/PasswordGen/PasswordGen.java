package PasswordGen;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGen {
    public static void main(String[] args) {
        // 1. 創建編碼器
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 2. 輸入你想加密的密碼
        String rawPassword = "123456";

        // 3. 生成哈希
        String encodedPassword = encoder.encode(rawPassword);

        // 4. 打印出來
        System.out.println("生成的密碼是: " + encodedPassword);

        // 5. 自己驗證一下 (模擬登錄過程)
        boolean matches = encoder.matches("123456", encodedPassword);
        System.out.println("驗證結果: " + matches);
    }
}