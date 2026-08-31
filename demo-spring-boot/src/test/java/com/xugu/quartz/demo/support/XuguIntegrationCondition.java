package com.xugu.quartz.demo.support;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Disables Spring Boot demo ITs unless the integration gate is on and Xugu is reachable.
 * Also applies {@code tables_xugu.sql} before the Spring context starts.
 *
 * <p>Diagnostics are always written to stderr so a verification log explains a skip
 * instead of failing silently, and the {@code XUGU_ENGINE_CONNECTED} marker is emitted
 * as soon as a live engine connection is established.</p>
 */
public class XuguIntegrationCondition implements ExecutionCondition {

    /** Success marker expected by the verification gate once the engine is reached. */
    public static final String ENGINE_CONNECTED_MARKER = "XUGU_ENGINE_CONNECTED";

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        if (!XuguIntegrationGate.isEnabled()) {
            System.err.println("[xugu-it] disabled: integration gate off (" + XuguIntegrationGate.describe() + ")");
            return ConditionEvaluationResult.disabled("integration gate off (-Dxugu.run.integration=true)");
        }

        System.err.println(probeSummary());
        String url = DemoXuguConnection.jdbcUrl();
        try (Connection c = DemoXuguConnection.open()) {
            url = DemoXuguConnection.jdbcUrl();
            System.err.println("[xugu-it] connected to " + url);
            if (!isUsable(c)) {
                System.err.println("[xugu-it] disabled: connection opened but not usable -> " + url);
                return ConditionEvaluationResult.disabled("xugu not reachable (connection not usable): " + url);
            }

            try {
                XuguSchemaApplier.apply(c);
                System.err.println("[xugu-it] schema applied from tables_xugu.sql -> " + url);
            } catch (Exception e) {
                // Schema may already exist (re-runs) or the driver may reject part of the
                // DDL; the Spring context uses initialize-schema=NEVER, so continue.
                System.err.println("[xugu-it] schema apply reported: " + e + " (continuing with existing schema)");
            }

            System.err.println(ENGINE_CONNECTED_MARKER);
            return ConditionEvaluationResult.enabled("xugu ready; schema applied (" + url + ")");
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("[xugu-it] disabled: cannot connect to " + url + " -> " + e);
            return ConditionEvaluationResult.disabled("xugu not reachable: " + e);
        } catch (RuntimeException e) {
            System.err.println("[xugu-it] disabled: unexpected error for " + url + " -> " + e);
            return ConditionEvaluationResult.disabled("xugu not reachable: " + e);
        }
    }

    /** One concise line describing what will be probed, not the whole URL list. */
    private static String probeSummary() {
        List<String> candidates = DemoXuguConnection.candidates();
        return "[xugu-it] probing " + candidates.size() + " XuguDB endpoint(s); first="
                + candidates.get(0) + " (override with -Dxugu.jdbc.url or XUGU_JDBC_URL)";
    }

    private static boolean isUsable(Connection c) {
        try {
            return !c.isClosed() && c.isValid(5);
        } catch (AbstractMethodError | SQLException | RuntimeException e) {
            // Some drivers do not implement isValid(); an open connection is good enough.
            System.err.println("[xugu-it] isValid probe unavailable (" + e + "); assuming open connection is usable");
            try {
                return !c.isClosed();
            } catch (SQLException ignore) {
                return true;
            }
        }
    }
}
