package com.drivingschool.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 公共数据库工具类（实验三重构时从各 DAO 中抽取出来）。
 * <p>
 * 配置来源优先级：环境变量 > classpath 下的 db.properties。
 * 这样部署时可以用环境变量覆盖，不必把密码写死在代码或 WAR 里，
 * 这是实验七"配置外置"部署加固的基础。
 */
public final class DBUtil {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
            // 驱动只需注册一次，MySQL8 的驱动类名为 com.mysql.cj.jdbc.Driver
            Class.forName(props.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (Exception e) {
            throw new IllegalStateException("初始化数据库驱动失败", e);
        }
        URL = firstNonNull(System.getenv("DB_URL"), props.getProperty("jdbc.url"));
        USER = firstNonNull(System.getenv("DB_USER"), props.getProperty("jdbc.username"));
        PASSWORD = firstNonNull(System.getenv("DB_PASSWORD"), props.getProperty("jdbc.password"));
    }

    private DBUtil() {
    }

    private static String firstNonNull(String first, String second) {
        return first != null && !first.trim().isEmpty() ? first : second;
    }

    /** 获取数据库连接，调用方负责在 try-with-resources 中关闭 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String currentUrl() {
        return URL;
    }
}
