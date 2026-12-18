package com.lineage.db;

import com.lineage.config.ConfigSQL;

/**
 * 依 sql.properties 的 DB_TYPE 建立 Database 實作（階段 B2）。
 *
 * DB_TYPE=mysql（預設）：c3p0 連線池連 MySQL／MariaDB，行為與 B1 前相同。
 * DB_TYPE=sqlite：單一檔案 SQLite 開發模式，登入與遊戲兩邊共用同一檔
 * （182_user 本來就是同一庫），MySQL 的 URL／帳密設定不使用。
 */
public final class Databases {

    private Databases() {
    }

    public static Database create(final String driver, final String url,
            final String user, final String password) {
        if (ConfigSQL.isSqlite()) {
            return new SqliteDatabase(ConfigSQL.DB_SQLITE_PATH);
        }
        if (ConfigSQL.DB_TYPE == null || "mysql".equals(ConfigSQL.DB_TYPE)) {
            return new C3p0Database(driver, url, user, password);
        }
        throw new IllegalStateException(
                "sql.properties DB_TYPE 不支援的值: " + ConfigSQL.DB_TYPE
                        + "（可用值: mysql / sqlite）");
    }
}
