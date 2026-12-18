package com.lineage;

import com.lineage.config.ConfigSQL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 測試連線池 (C3P0) 在高併發下的穩定性
 */
public class DatabaseConcurrencyTest {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== [場景 3] 資料庫連線池併發壓力測試開始 ===");
        try {
            ConfigSQL.load();
            DatabaseFactory.setDatabaseSettings();
            
            int threadCount = 20; // 併發執行緒
            int iterationsPerThread = 50; // 每執行緒請求數
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger errorCount = new AtomicInteger(0);

            System.out.println("[啟動] 開始發起 " + (threadCount * iterationsPerThread) + " 次連線請求...");
            long startTime = System.currentTimeMillis();

            for (int i = 0; i < threadCount; i++) {
                executor.execute(() -> {
                    for (int j = 0; j < iterationsPerThread; j++) {
                        try (Connection conn = DatabaseFactory.get().getConnection();
                             Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery("SELECT 1")) {
                            if (rs.next()) {
                                successCount.incrementAndGet();
                            }
                        } catch (Exception e) {
                            errorCount.incrementAndGet();
                            System.err.println("連線失敗: " + e.getMessage());
                        }
                    }
                });
            }

            executor.shutdown();
            executor.awaitTermination(60, TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();
            System.out.println("----------------------------------------");
            System.out.println(String.format(" 測試結果: 總請求: %d | 成功: %d | 失敗: %d", 
                threadCount * iterationsPerThread, successCount.get(), errorCount.get()));
            System.out.println(" 總耗時: " + (endTime - startTime) + " ms");
            System.out.println("----------------------------------------");
            
            if (errorCount.get() == 0) {
                System.out.println("[成功] 連線池在高併發下表現完美。");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("=== [場景 3] 測試完成 ===\n");
    }
}
