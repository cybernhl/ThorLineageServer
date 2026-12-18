package com.lineage;

import com.lineage.config.ConfigSQL;
import com.lineage.server.datatables.lock.AccountReading;
import com.lineage.server.templates.L1Account;
import java.sql.Timestamp;

public class AccountLifecycleTest {
    public static void main(String[] args) {
        System.out.println("=== [場景 1] 帳號生命週期測試開始 ===");
        try {
            ConfigSQL.load();
            DatabaseFactoryLogin.setDatabaseSettings();
            AccountReading.get().load(); // 預載入

            String testAcc = "testuser" + System.currentTimeMillis() % 1000;
            
            // 1. 測試創建
            System.out.println("[步驟 1] 嘗試自動創建帳號: " + testAcc);
            L1Account acc = AccountReading.get().create(testAcc, "pass123", "127.0.0.1", "00:00:00:00:00", "spw123");
            
            if (acc != null && AccountReading.get().isAccount(testAcc)) {
                System.out.println("[成功] 帳號創建成功且 SQL 讀取驗證通過。");
                
                // 2. 測試更新 (涉及 Timestamp)
                System.out.println("[步驟 2] 測試更新最後活動時間...");
                acc.set_ip("192.168.1.1");
                AccountReading.get().updateLastActive(acc);
                
                L1Account updatedAcc = AccountReading.get().getAccount(testAcc);
                System.out.println("      > 更新後的 IP: " + updatedAcc.get_ip());
                System.out.println("      > 更新後的最後活動時間: " + updatedAcc.get_lastactive());

                // 3. 測試密碼變更
                System.out.println("[步驟 3] 測試密碼更新...");
                AccountReading.get().updatePwd(testAcc, "newpass456");
                if ("newpass456".equals(AccountReading.get().getAccount(testAcc).get_password())) {
                    System.out.println("[成功] 密碼持久化驗證成功。");
                }
            } else {
                System.err.println("[失敗] 帳號創建失敗！");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("=== [場景 1] 測試完成 ===\n");
    }
}
