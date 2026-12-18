package com.lineage;

import java.sql.Connection;

import com.lineage.config.ConfigSQL;
import com.lineage.db.Database;
import com.lineage.db.Databases;

/**
 * 資料庫連接設置管理
 *
 * 階段 B2：實際連線實作委派給 com.lineage.db.Databases 依
 * sql.properties 的 DB_TYPE 建立（mysql=c3p0 連線池、sqlite=檔案型
 * 開發模式），本類只保留單例與設定入口，呼叫端不變。
 */
public class DatabaseFactory implements Database {

    // 驅動程式
    private static String _driver;
    // 資料庫位置
    private static String _url;
    // 使用者名稱
    private static String _user;
    // 使用者密碼
    private static String _password;

    private Database _delegate;

    /**
     * 靜態初始化器，由JVM來保證線程安全.
     */
    private static class Holder {
        static DatabaseFactory instance = new DatabaseFactory();
    }

    /**
     * 取得該類的實例.
     */
    public static Database get() {
        Holder.instance.ensureDelegate();
        return Holder.instance;
    }

    private DatabaseFactory() {
    }

    private synchronized void ensureDelegate() {
        if (this._delegate == null) {
            this._delegate = Databases.create(_driver, _url, _user, _password);
        }
    }

    /**
     * 初始化設置
     */
    public static void setDatabaseSettings() {
        _driver = ConfigSQL.DB_DRIVER;
        _url = ConfigSQL.DB_URL1 + ConfigSQL.DB_URL2 + ConfigSQL.DB_URL3;
        _user = ConfigSQL.DB_LOGIN;
        _password = ConfigSQL.DB_PASSWORD;
    }

    /**
     * 資料庫連線關閉
     */
    @Override
    public void shutdown() {
        if (this._delegate != null) {
            this._delegate.shutdown();
            this._delegate = null;
        }
    }

    /**
     * 傳回資料庫連接.
     *
     * @return Connection
     */
    @Override
    public Connection getConnection() {
        ensureDelegate();
        return this._delegate.getConnection();
    }
}
