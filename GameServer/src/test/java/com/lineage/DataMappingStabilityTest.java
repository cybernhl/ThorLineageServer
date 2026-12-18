package com.lineage;

import com.lineage.config.ConfigSQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DataMappingStabilityTest {
    public static void main(String[] args) {
        System.out.println("=== [場景 2] 複雜型態映射穩定性測試 ===");
        try {
            ConfigSQL.load();
            DatabaseFactory.setDatabaseSettings();

            try (Connection con = DatabaseFactory.get().getConnection()) {
                // 測試 mapids 表 (Double, Boolean)
                System.out.println("[步驟 1] 檢查 mapids 欄位映射 (Double/Boolean)...");
                try (PreparedStatement ps = con.prepareStatement("SELECT mapid, drop_rate, underwater FROM mapids LIMIT 3");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        System.out.println(String.format("      > Map: %d | DropRate: %.2f | Underwater: %b", 
                            rs.getInt(1), rs.getDouble(2), rs.getBoolean(3)));
                    }
                }

                // 測試 weapon 表 (Byte/TINYINT)
                System.out.println("[步驟 2] 檢查 weapon 欄位映射 (Byte/TINYINT)...");
                try (PreparedStatement ps = con.prepareStatement("SELECT item_id, add_str, use_royal FROM weapon LIMIT 3");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        // 測試 getByte 是否會因為 TINYINT(4) 報錯
                        byte addStr = rs.getByte("add_str");
                        boolean useRoyal = rs.getBoolean("use_royal");
                        System.out.println(String.format("      > Weapon: %d | AddStr: %d | UseRoyal: %b", 
                            rs.getInt(1), addStr, useRoyal));
                    }
                }
            }
            System.out.println("[成功] 所有基礎型態與 SQL 欄位映射驗證正常。");
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("=== [場景 2] 測試完成 ===\n");
    }
}
