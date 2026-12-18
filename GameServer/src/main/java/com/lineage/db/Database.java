package com.lineage.db;

import java.sql.Connection;

/**
 * 資料庫存取入口介面（階段 B 第一步）。
 *
 * 呼叫端只依賴此介面取得 Connection，不直接依賴連線池實作
 * （目前為 c3p0，藏在 DatabaseFactory／DatabaseFactoryLogin 內）。
 * 後續步驟在此介面後加入 SQLite 開發模式實作（B2），
 * 並逐個 DataTable 抽 Repository（B3），呼叫端不需再改。
 */
public interface Database {

    /**
     * 傳回資料庫連接。呼叫端負責關閉（try-with-resources）。
     *
     * @return Connection
     */
    Connection getConnection();

    /**
     * 資料庫連線池關閉。
     */
    void shutdown();
}
