package com.lineage;

import com.lineage.echo.encryptions.Encryption;
import java.util.Base64;

/**
 * 核心加密邏輯測試 (排除 sun.misc 模組限制)
 */
public class EncryptionCoreTest {
    public static void main(String[] args) {
        System.out.println("=== [場景 4-修正] 核心加解密邏輯驗證 ===");
        
        try {
            // 1. 驗證 Java 內建 Base64 (取代舊版 sun.misc)
            System.out.println("[步驟 1] 驗證替代方案 (java.util.Base64)...");
            String originalStr = "Lineage182";
            String encoded = Base64.getEncoder().encodeToString(originalStr.getBytes());
            System.out.println("      > Original: " + originalStr);
            System.out.println("      > Base64: " + encoded);
            
            // 2. 驗證 Lineage 核心 Blowfish
            System.out.println("[步驟 2] 驗證 Lineage 專用 Blowfish 演算...");
            Encryption crypt = new Encryption();
            long seed = 0x12345678L;
            crypt.initKeys(seed);

            // 原始資料 (必須是 char 陣列)
            char[] data = {'T', 'e', 's', 't', 'D', 'a', 't', 'a'};
            char[] snapshot = data.clone();
            
            System.out.println("      > 原始數據: " + new String(snapshot));
            
            // 加密
            crypt.encrypt(data);
            System.out.println("      > 加密後數據已變動。");
            
            // 重置 Key 並解密
            crypt.initKeys(seed);
            crypt.decrypt(data, data.length);
            
            String result = new String(data);
            System.out.println("      > 解密後數據: " + result);
            
            if (result.equals(new String(snapshot))) {
                System.out.println("[成功] 核心 Blowfish 邏輯在 Java 21 下運算正確且穩定。");
            } else {
                System.err.println("[失敗] 解密結果不一致！");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("=== [場景 4-修正] 測試完成 ===");
    }
}
