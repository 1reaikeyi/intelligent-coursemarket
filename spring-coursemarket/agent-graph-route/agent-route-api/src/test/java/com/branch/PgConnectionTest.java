package com.branch;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PostgreSQL 连接测试
 * <p>
 * 不启动 Spring 上下文，直接用 JDBC 验证数据库侧是否就绪。
 */
class PgConnectionTest {

    private static final String URL = env("PG_URL", "jdbc:postgresql://192.168.80.130:5432/use_graph_route");
    private static final String USER = env("PG_USER", "postgres");
    private static final String PASSWORD = env("PG_PASSWORD", "111222");

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private Connection open() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @Test
    @DisplayName("1. 数据库连接")
    void connect() throws Exception {
        try (Connection conn = open()) {
            assertTrue(conn.isValid(5), "连接不可用");
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT current_database(), version()")) {
                rs.next();
                System.out.println("[OK] 连接成功，数据库=" + rs.getString(1));
                System.out.println("[OK] 服务端版本=" + rs.getString(2));
            }
        }
    }

    @Test
    @DisplayName("2. 业务表")
    void tables() throws Exception {
        Set<String> expected = Set.of("chat_session", "chat_record", "course");
        try (Connection conn = open();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT tablename FROM pg_tables WHERE schemaname = 'public'")) {
            Set<String> tables = new HashSet<>();
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
            System.out.println("[INFO] public 下的表=" + tables);
            for (String table : expected) {
                assertTrue(tables.contains(table), "缺少表 " + table + "，请执行 sql/route-pg.sql");
            }
        }
    }

}
