package com.lineage;

import java.net.Socket;
import java.io.OutputStream;
import java.io.InputStream;

/**
 * 模擬 Client App 連線到 GameServer
 */
public class ClientSimulation {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 2060; // GameServer 預設連線埠

        System.out.println("=== [Client] 嘗試連線至 GameServer (" + host + ":" + port + ") ===");
        
        // 嘗試連線多次，因為 Server 需要啟動時間
        for (int i = 1; i <= 20; i++) {
            try (Socket socket = new Socket(host, port)) {
                System.out.println("=== [Client] 第 " + i + " 次嘗試：連線成功！ ===");
                
                // 這裡可以模擬發送封包 (例如 Server Version 請求)
                OutputStream out = socket.getOutputStream();
                out.write(new byte[]{0x0a, 0x00, 0x00}); // 範例假封包
                out.flush();
                
                System.out.println("=== [Client] 已向 Server 發送測試數據。 ===");
                
                // 等待一下接收回應
                Thread.sleep(2000);
                break;
            } catch (Exception e) {
                System.out.println("=== [Client] 第 " + i + " 次連線嘗試失敗 (Server 可能還在啟動中...) ===");
                try { Thread.sleep(5000); } catch (InterruptedException ie) {}
            }
        }
        System.out.println("=== [Client] 模擬結束 ===");
    }
}
