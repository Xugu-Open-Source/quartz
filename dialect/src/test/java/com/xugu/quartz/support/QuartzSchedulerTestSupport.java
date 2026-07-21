package com.xugu.quartz.support;

import org.junit.jupiter.api.Assumptions;
import org.quartz.Scheduler;
import org.quartz.impl.StdSchedulerFactory;

import java.sql.Connection;
import java.util.Properties;

/**
 * Shared helpers for gated Quartz + XuguDB integration tests.
 *
 * <p>Callers must {@code scheduler.shutdown(true)} in {@code @AfterEach}.
 */
public final class QuartzSchedulerTestSupport {

    private QuartzSchedulerTestSupport() {
    }

    public static void assumeLive() {
        Assumptions.assumeTrue(XuguITGate.isEnabled(), "integration gate off");
        try (Connection c = XuguTestConnection.open()) {
            Assumptions.assumeTrue(c.isValid(3), "xugu not reachable");
        } catch (Exception e) {
            Assumptions.assumeTrue(false, "xugu not reachable: " + e.getMessage());
        }
    }

    /**
     * Drops/creates Quartz tables then starts a scheduler.
     */
    public static Scheduler startFresh(String name, boolean clustered) throws Exception {
        return startFresh(name, clustered, false);
    }

    /**
     * Drops/creates Quartz tables then starts a scheduler.
     *
     * @param useProperties when true, JobDataMap is stored as string properties
     */
    public static Scheduler startFresh(String name, boolean clustered, boolean useProperties)
            throws Exception {
        Scheduler scheduler = createFresh(name, clustered, useProperties, null);
        scheduler.start();
        return scheduler;
    }

    /**
     * Drops/creates Quartz tables and returns an unstarted scheduler.
     *
     * @param overrides optional extra Quartz properties (e.g. misfireThreshold)
     */
    public static Scheduler createFresh(String name, boolean clustered, boolean useProperties,
                                        Properties overrides) throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
        }
        return createScheduler(name, clustered, useProperties, overrides);
    }

    public static Scheduler startScheduler(String instanceName, boolean clustered) throws Exception {
        return startScheduler(instanceName, clustered, false);
    }

    public static Scheduler startScheduler(String instanceName, boolean clustered, boolean useProperties)
            throws Exception {
        Scheduler scheduler = createScheduler(instanceName, clustered, useProperties, null);
        scheduler.start();
        return scheduler;
    }

    public static Scheduler createScheduler(String instanceName, boolean clustered, boolean useProperties,
                                            Properties overrides) throws Exception {
        Properties props = baseProps(instanceName, clustered, useProperties);
        if (overrides != null) {
            props.putAll(overrides);
        }
        StdSchedulerFactory factory = new StdSchedulerFactory(props);
        return factory.getScheduler();
    }

    private static Properties baseProps(String instanceName, boolean clustered, boolean useProperties) {
        Properties props = new Properties();
        props.setProperty("org.quartz.scheduler.instanceName", instanceName);
        props.setProperty("org.quartz.scheduler.instanceId", "AUTO");
        props.setProperty("org.quartz.threadPool.class", "org.quartz.simpl.SimpleThreadPool");
        props.setProperty("org.quartz.threadPool.threadCount", "4");
        props.setProperty("org.quartz.jobStore.class", "org.quartz.impl.jdbcjobstore.JobStoreTX");
        props.setProperty("org.quartz.jobStore.driverDelegateClass", "com.xugu.quartz.XuguDelegate");
        props.setProperty("org.quartz.jobStore.tablePrefix", "QRTZ_");
        props.setProperty("org.quartz.jobStore.dataSource", "xuguDS");
        props.setProperty("org.quartz.jobStore.isClustered", Boolean.toString(clustered));
        props.setProperty("org.quartz.jobStore.clusterCheckinInterval", "1000");
        props.setProperty("org.quartz.jobStore.useProperties", Boolean.toString(useProperties));
        props.setProperty("org.quartz.dataSource.xuguDS.driver", XuguTestConnection.DRIVER);
        props.setProperty("org.quartz.dataSource.xuguDS.URL", XuguTestConnection.jdbcUrl());
        props.setProperty("org.quartz.dataSource.xuguDS.user", XuguTestConnection.user());
        props.setProperty("org.quartz.dataSource.xuguDS.password", XuguTestConnection.password());
        props.setProperty("org.quartz.dataSource.xuguDS.maxConnections", "8");
        props.setProperty("org.quartz.dataSource.xuguDS.validationQuery", "SELECT 1");
        return props;
    }
}
