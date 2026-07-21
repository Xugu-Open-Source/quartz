package com.xugu.quartz.demo.support;

/**
 * Gates live XuguDB integration tests for the Spring Boot demo.
 * Enable with {@code -Dxugu.run.integration=true} or {@code XUGU_RUN_IT=true}.
 */
public final class XuguIntegrationGate {

    public static final String SYSTEM_PROPERTY = "xugu.run.integration";
    public static final String ENV_VAR = "XUGU_RUN_IT";

    private XuguIntegrationGate() {
    }

    public static boolean isEnabled() {
        return "true".equalsIgnoreCase(System.getProperty(SYSTEM_PROPERTY))
                || "true".equalsIgnoreCase(System.getenv(ENV_VAR));
    }
}
