package com.xugu.quartz.demo.support;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JDBC helper for gated demo IT (mirrors dialect {@code XuguTestConnection}).
 */
public final class DemoXuguConnection {

    public static final String DRIVER = "com.xugu.cloudjdbc.Driver";

    private static final String DEFAULT_URL =
            "jdbc:xugu://127.0.0.1:5138/quartz_it?compatiblemode=NONE";
    private static final String DEFAULT_USER = "SYSDBA";
    private static final String DEFAULT_PASSWORD = "SYSDBA";

    private static final Pattern QUERY_PARAM =
            Pattern.compile("(?:^|[?&])([^=&]+)=([^&]*)");

    private DemoXuguConnection() {
    }

    public static String jdbcUrl() {
        String fromEnv = System.getenv("XUGU_JDBC_URL");
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        return DEFAULT_URL;
    }

    public static String user() {
        String fromEnv = System.getenv("XUGU_USER");
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        String parsed = queryParam(jdbcUrl(), "user");
        return parsed != null ? parsed : DEFAULT_USER;
    }

    public static String password() {
        String fromEnv = System.getenv("XUGU_PASSWORD");
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        String parsed = queryParam(jdbcUrl(), "password");
        return parsed != null ? parsed : DEFAULT_PASSWORD;
    }

    public static Connection open() throws SQLException, ClassNotFoundException {
        Class.forName(DRIVER);
        return DriverManager.getConnection(jdbcUrl(), user(), password());
    }

    private static String queryParam(String url, String name) {
        int q = url.indexOf('?');
        if (q < 0) {
            return null;
        }
        Matcher m = QUERY_PARAM.matcher(url.substring(q + 1));
        while (m.find()) {
            if (name.equalsIgnoreCase(m.group(1))) {
                return m.group(2);
            }
        }
        return null;
    }
}
