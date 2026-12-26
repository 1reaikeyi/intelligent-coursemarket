package com.branch;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PostgreSQL + pgvector 连接测试
 * <p>
 * 不启动 Spring 上下文，直接用 JDBC 验证数据库侧是否就绪，
 * 便于区分「数据库连不上」和「Spring 配置没加载」两类问题。
 */
class PgVectorConnectionTest {

    /**
     * 与 Nacos 中 spring.datasource 保持一致，可用环境变量 PG_URL / PG_USER / PG_PASSWORD 覆盖
     */
    private static final String URL = env("PG_URL", "jdbc:postgresql://192.168.80.130:5432/use_rag");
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
    @DisplayName("2. vector / uuid-ossp 扩展")
    void extensions() throws Exception {
        try (Connection conn = open();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT extname FROM pg_extension WHERE extname IN ('vector', 'uuid-ossp')")) {
            Set<String> found = new HashSet<>();
            while (rs.next()) {
                found.add(rs.getString(1));
            }
            System.out.println("[INFO] 已安装扩展=" + found);
            assertTrue(found.contains("vector"), "缺少 vector 扩展，请执行 CREATE EXTENSION IF NOT EXISTS vector;");
            assertTrue(found.contains("uuid-ossp"),
                    "缺少 uuid-ossp 扩展，请执行 CREATE EXTENSION IF NOT EXISTS \"uuid-ossp\";");
        }
    }

    @Test
    @DisplayName("3. 业务表")
    void tables() throws Exception {
        Set<String> expected = Set.of("chat_session", "chat_record");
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
                assertTrue(tables.contains(table), "缺少表 " + table + "，请执行 sql/rag-pg.sql");
            }
        }
    }

    @Test
    @DisplayName("4. 向量写入与余弦检索")
    void vectorRoundTrip() throws Exception {
        String vector = buildVector();
        try (Connection conn = open()) {
            // 测试数据最后回滚，不污染库
            conn.setAutoCommit(false);
            try {
                UUID id = UUID.randomUUID();
                String insertSql = """
                        INSERT INTO vector_store (id, content, metadata, embedding)
                        VALUES (?, ?, ?::json, ?::vector)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setObject(1, id);
                    ps.setString(2, "连接测试");
                    ps.setString(3, "{\"source\":\"connection-test\"}");
                    ps.setString(4, vector);
                    assertEquals(1, ps.executeUpdate());
                }

                String searchSql = """
                        SELECT content, 1 - (embedding <=> ?::vector) AS similarity
                        FROM vector_store
                        WHERE id = ?
                        """;
                try (PreparedStatement ps = conn.prepareStatement(searchSql)) {
                    ps.setString(1, vector);
                    ps.setObject(2, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        assertTrue(rs.next(), "写入后检索不到数据");
                        double similarity = rs.getDouble("similarity");
                        System.out.printf("[OK] 写入并检索成功，content=%s，自身相似度=%.4f%n",
                                rs.getString("content"), similarity);
                        assertTrue(similarity > 0.99, "自身相似度应接近 1，实际=" + similarity);
                    }
                }
            } finally {
                conn.rollback();
            }
        }
    }

    /**
     * 生成测试向量：[1,0,0,...]，维度与 embedding 列一致
     */
    private String buildVector() {
        StringBuilder sb = new StringBuilder("[1");
        for (int i = 1; i < 1560; i++) {
            sb.append(",0");
        }
        return sb.append(']').toString();
    }
}
