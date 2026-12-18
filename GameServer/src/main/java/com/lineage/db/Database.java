package com.lineage.db;

import java.sql.Connection;

/**
 * 資料庫存取入口介面（階段 B 第一步）。
 *
 * 呼叫端只依賴此介面取得 Connection，不直接依賴實作：
 * MySQL／MariaDB 為 C3p0Database、SQLite 開發模式為 SqliteDatabase
 * （階段 B2，sql.properties 的 DB_TYPE 切換，預設 mysql）。
 * 後續逐個 DataTable 抽 Repository（B3），呼叫端不需再改。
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
