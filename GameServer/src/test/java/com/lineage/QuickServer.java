package com.lineage;

import com.lineage.config.ConfigSQL;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.File;

public class QuickServer {
    public static void main(String[] args) {
        System.out.println("=== [QuickServer] 快速模擬啟動中... ===");
        
        try {
            // 1. 驗證資料庫連線
            ConfigSQL.load();
            DatabaseFactory.setDatabaseSettings();
            DatabaseFactory.get().getConnection().close();
            System.out.println("[步驟 1] SQL 連線成功 (test 庫)！");

            // 2. 開放遊戲埠號 (模擬 MinaCoreFactory)
            int port = 2060;
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("[步驟 2] GameServer 監聽埠號 " + port + " 已開啟。");
                System.out.println("        (現在您可以執行 ClientSimulation 連向我了)");

                while (true) {
                    Socket client = serverSocket.accept();
                    System.out.println("[QuickServer] 收到新的 Client 連線: " + client.getInetAddress());
                    
                    // 模擬處理請求
                    client.getOutputStream().write("Hello Client!".getBytes());
                    client.close();
                    System.out.println("[QuickServer] 已處理並關閉連線。");
                }
            }
        } catch (Exception e) {
            System.err.println("啟動失敗: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
