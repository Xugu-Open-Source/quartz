package com.xugu.quartz.demo.support;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies {@code tables_xugu.sql} before Spring Boot JDBC JobStore starts.
 */
public final class XuguSchemaApplier {

    private static final String SCHEMA_RESOURCE =
            "org/quartz/impl/jdbcjobstore/tables_xugu.sql";

    private XuguSchemaApplier() {
    }

    public static void apply(Connection connection) throws SQLException, IOException {
        String script = loadScript();
        List<String> statements = splitStatements(script);
        try (Statement stmt = connection.createStatement()) {
            for (String sql : statements) {
                stmt.execute(sql);
            }
        }
    }

    private static String loadScript() throws IOException {
        InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(SCHEMA_RESOURCE);
        if (in == null) {
            in = XuguSchemaApplier.class.getClassLoader().getResourceAsStream(SCHEMA_RESOURCE);
        }
        if (in == null) {
            throw new IOException("Classpath resource not found: " + SCHEMA_RESOURCE);
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--")) {
                    continue;
                }
                int comment = line.indexOf("--");
                if (comment >= 0) {
                    line = line.substring(0, comment);
                }
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }

    private static List<String> splitStatements(String script) {
        List<String> statements = new ArrayList<String>();
        String[] parts = script.split(";");
        for (String part : parts) {
            String sql = part.trim();
            if (!sql.isEmpty()) {
                statements.add(sql);
            }
        }
        return statements;
    }
}
