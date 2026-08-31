package com.xugu.quartz.support;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JDBC connection helper for gated XuguDB IT.
 *
 * <p>Resolution order: {@code -Dxugu.jdbc.url} system property, then
 * {@code XUGU_JDBC_URL} / {@code XUGU_USER} / {@code XUGU_PASSWORD} environment
 * variables, then the lab default.</p>
 *
 * <p>The default is the lab XuguDB node verified in {@code docs/verification.md}
 * ({@code 192.168.2.239:5287}, database {@code SYSTEM}). The previous default
 * {@code 127.0.0.1:5138} is documented there as unreachable/obsolete. When using a
 * dedicated IT schema, override the URL and {@code CREATE DATABASE quartz_it}.</p>
 */
public final class XuguTestConnection {

    public static final String DRIVER = "com.xugu.cloudjdbc.Driver";

    /** Verified lab node1 endpoint (see docs/verification.md "Live"). */
    private static final String DEFAULT_URL =
            "jdbc:xugu://192.168.2.239:5287/SYSTEM?compatiblemode=NONE&charset=UTF8";
    private static final String DEFAULT_USER = "SYSDBA";
    private static final String DEFAULT_PASSWORD = "SYSDBA";

    private static final Pattern QUERY_PARAM =
            Pattern.compile("(?:^|[?&])([^=&]+)=([^&]*)");

    private XuguTestConnection() {
    }

    public static String jdbcUrl() {
        String fromProperty = System.getProperty("xugu.jdbc.url");
        if (fromProperty != null && !fromProperty.trim().isEmpty()) {
            return fromProperty.trim();
        }
        String fromEnv = System.getenv("XUGU_JDBC_URL");
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        return DEFAULT_URL;
    }

    public static String user() {
        String fromProperty = System.getProperty("xugu.user");
        if (fromProperty != null && !fromProperty.trim().isEmpty()) {
            return fromProperty.trim();
        }
        String fromEnv = System.getenv("XUGU_USER");
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        String parsed = queryParam(jdbcUrl(), "user");
        return parsed != null ? parsed : DEFAULT_USER;
    }

    public static String password() {
        String fromProperty = System.getProperty("xugu.password");
        if (fromProperty != null && !fromProperty.trim().isEmpty()) {
            return fromProperty.trim();
        }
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
