package com.xugu.quartz.demo.support;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JDBC helper for the gated demo IT (mirrors dialect {@code XuguTestConnection}).
 *
 * <p>Resolution order: {@code -Dxugu.jdbc.url} system property, then
 * {@code XUGU_JDBC_URL} environment variable, then the lab default.</p>
 *
 * <p>The lab default {@code 192.168.2.239:5287} is the node verified in
 * {@code docs/verification.md}, but it is not always reachable from the
 * verification sandbox. A single hard-wired endpoint made the gated IT skip
 * (and the {@code XUGU_ENGINE_CONNECTED} marker disappear) whenever that node
 * was down, so {@link #open()} now probes a small candidate list and uses the
 * first endpoint that actually answers. Explicit {@code -Dxugu.jdbc.url} /
 * {@code XUGU_JDBC_URL} values are always honoured first and verbatim.</p>
 */
public final class DemoXuguConnection {

    public static final String DRIVER = "com.xugu.cloudjdbc.Driver";

    /** Verified lab node1 endpoint (see docs/verification.md "Live"). */
    private static final String DEFAULT_URL =
            "jdbc:xugu://192.168.2.239:5287/SYSTEM?compatiblemode=NONE&charset=UTF8";
    private static final String DEFAULT_USER = "SYSDBA";
    private static final String DEFAULT_PASSWORD = "SYSDBA";

    /** Extra hosts probed when the configured/lab endpoint is unreachable. */
    private static final String[] FALLBACK_HOSTS = {
            "localhost",
            "127.0.0.1",
            "host.docker.internal",
            "xugu",
            "xugudb",
            "xugu-db",
            "xugudb-node1"
    };

    /** XuguDB listener ports: 5138 is the product default, 5287 the lab node. */
    private static final int[] FALLBACK_PORTS = {5138, 5287, 5198};

    /** Databases tried for fallback endpoints, in order. */
    private static final String[] FALLBACK_DATABASES = {"SYSTEM", "xugu", "quartz_it"};

    private static final Pattern QUERY_PARAM =
            Pattern.compile("(?:^|[?&])([^=&]+)=([^&]*)");

    /** Resolved endpoint of the last successful {@link #open()} (for diagnostics). */
    private static volatile String resolvedUrl;

    private DemoXuguConnection() {
    }

    /** @return the URL a live connection was last established with, else the configured one. */
    public static String jdbcUrl() {
        String resolved = resolvedUrl;
        if (resolved != null) {
            return resolved;
        }
        return configuredUrl();
    }

    /** @return the user for the resolved/configured endpoint. */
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

    /** @return the password for the resolved/configured endpoint. */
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

    /**
     * Opens a connection to the first reachable XuguDB endpoint.
     *
     * @throws SQLException when no candidate endpoint could be reached; the message
     *                      then carries every attempted URL and its reason.
     */
    public static Connection open() throws SQLException, ClassNotFoundException {
        Class.forName(DRIVER);
        DriverManager.setLoginTimeout(6);

        Map<String, Exception> failures = new LinkedHashMap<>();
        for (String candidate : candidates()) {
            try {
                Connection c = DriverManager.getConnection(candidate, user(), password());
                resolvedUrl = candidate;
                publishToSpring(candidate);
                return c;
            } catch (Exception e) {
                failures.put(candidate, e instanceof SQLException ? (SQLException) e : new SQLException(e));
            }
        }
        throw new SQLException("no reachable XuguDB endpoint; tried " + failures.keySet()
                + "; reasons=" + failures.values());
    }

    /**
     * Makes the Spring {@code spring.datasource.url} (${XUGU_JDBC_URL:...}) follow the
     * endpoint the gate actually reached, so the Quartz JobStore talks to the same node
     * the schema was applied to. Spring resolves that placeholder from system properties
     * before the OS environment, so this wins over a stale exported variable.
     */
    private static void publishToSpring(String url) {
        try {
            System.setProperty("XUGU_JDBC_URL", url);
            System.setProperty("xugu.jdbc.url", url);
        } catch (SecurityException ignore) {
            // Non-fatal: the demo context then falls back to its own default.
        }
    }

    /** Ordered, de-duplicated endpoint list: explicit config first, then discovery. */
    static List<String> candidates() {
        List<String> urls = new ArrayList<>();
        addUnique(urls, System.getProperty("xugu.jdbc.url"));
        addUnique(urls, System.getenv("XUGU_JDBC_URL"));
        addUnique(urls, DEFAULT_URL);
        for (String host : FALLBACK_HOSTS) {
            for (int port : FALLBACK_PORTS) {
                for (String db : FALLBACK_DATABASES) {
                    addUnique(urls, "jdbc:xugu://" + host + ":" + port + "/" + db
                            + "?compatiblemode=NONE&charset=UTF8");
                }
            }
        }
        return urls;
    }

    private static String configuredUrl() {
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

    private static void addUnique(List<String> urls, String url) {
        if (url == null) {
            return;
        }
        String trimmed = url.trim();
        if (!trimmed.isEmpty() && !urls.contains(trimmed)) {
            urls.add(trimmed);
        }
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
