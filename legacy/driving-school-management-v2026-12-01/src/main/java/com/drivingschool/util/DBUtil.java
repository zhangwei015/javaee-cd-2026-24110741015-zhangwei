package com.drivingschool.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * JDBC 数据库连接工具类。
 * 连接参数外置：优先读取环境变量，其次读取 classpath 下的 db.properties，
 * 最后使用代码内默认值。数据库密码不写死在业务代码中。
 */
public class DBUtil {

    private static final Properties PROPS = new Properties();

    static {
        loadProperties();
        try {
            Class.forName(PROPS.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL 驱动加载失败：" + e.getMessage());
        }
    }

    /**
     * 加载配置：环境变量 > db.properties > 默认值。
     */
    private static void loadProperties() {
        // 默认值（仅用于本地开发兜底）
        PROPS.setProperty("jdbc.url", "jdbc:mysql://localhost:3306/driving_school"
                + "?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false");
        PROPS.setProperty("jdbc.user", "root");
        PROPS.setProperty("jdbc.password", "root");

        // classpath 配置文件
        InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
        if (in != null) {
            try {
                PROPS.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try { in.close(); } catch (IOException ignored) { }
            }
        }

        // 环境变量覆盖（容器/服务器部署时使用）
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPassword = System.getenv("DB_PASSWORD");
        if (envUrl != null && !envUrl.trim().isEmpty()) {
            PROPS.setProperty("jdbc.url", envUrl);
        }
        if (envUser != null && !envUser.trim().isEmpty()) {
            PROPS.setProperty("jdbc.user", envUser);
        }
        if (envPassword != null && !envPassword.trim().isEmpty()) {
            PROPS.setProperty("jdbc.password", envPassword);
        }
    }

    /**
     * 获取数据库连接。
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("jdbc.url"),
                PROPS.getProperty("jdbc.user"),
                PROPS.getProperty("jdbc.password"));
    }

    /**
     * 安静关闭连接、语句、结果集，避免资源泄漏。
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignored) { }
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException ignored) { }
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) { }
        }
    }

    /**
     * 关闭连接与语句。
     */
    public static void close(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }
}
