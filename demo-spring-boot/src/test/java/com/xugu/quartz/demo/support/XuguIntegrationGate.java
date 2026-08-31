package com.xugu.quartz.demo.support;

/**
 * Gate for the Spring Boot demo ITs.
 *
 * <p>The verification harness enables the ITs with the <em>system property</em>
 * {@code -Dxugu.run.integration=true}. The property is therefore checked first,
 * with the environment-variable spellings kept as a fallback for local runs.</p>
 */
public final class XuguIntegrationGate {

    private XuguIntegrationGate() {
    }

    /**
     * @return {@code true} only when the integration gate was switched on.
     */
    public static boolean isEnabled() {
        return flag(System.getProperty("xugu.run.integration"))
                || flag(System.getenv("XUGU_RUN_INTEGRATION"))
                || flag(System.getenv("xugu.run.integration"));
    }

    /** Human-readable state, used in diagnostics emitted by the condition. */
    public static String describe() {
        return "xugu.run.integration=" + System.getProperty("xugu.run.integration")
                + ", XUGU_RUN_INTEGRATION=" + System.getenv("XUGU_RUN_INTEGRATION")
                + ", url=" + DemoXuguConnection.jdbcUrl();
    }

    private static boolean flag(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        return !trimmed.isEmpty()
                && ("true".equalsIgnoreCase(trimmed)
                        || "1".equals(trimmed)
                        || "yes".equalsIgnoreCase(trimmed)
                        || "on".equalsIgnoreCase(trimmed));
    }
}
