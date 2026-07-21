package com.xugu.quartz.demo.support;

import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.sql.Connection;

/**
 * Disables Spring Boot demo ITs unless the integration gate is on and Xugu is reachable.
 * Also applies {@code tables_xugu.sql} before the Spring context starts.
 */
public class XuguIntegrationCondition implements ExecutionCondition {

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        if (!XuguIntegrationGate.isEnabled()) {
            return ConditionEvaluationResult.disabled("integration gate off");
        }
        try (Connection c = DemoXuguConnection.open()) {
            if (!c.isValid(3)) {
                return ConditionEvaluationResult.disabled("xugu not reachable");
            }
            XuguSchemaApplier.apply(c);
            return ConditionEvaluationResult.enabled("xugu ready; schema applied");
        } catch (Exception e) {
            return ConditionEvaluationResult.disabled("xugu not reachable: " + e.getMessage());
        }
    }
}
