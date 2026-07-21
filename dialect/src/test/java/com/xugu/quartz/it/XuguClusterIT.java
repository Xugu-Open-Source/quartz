package com.xugu.quartz.it;

import com.xugu.quartz.it.jobs.RecordingJob;
import com.xugu.quartz.support.QuartzSchedulerTestSupport;
import com.xugu.quartz.support.XuguSchemaApplier;
import com.xugu.quartz.support.XuguTestConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.impl.SchedulerRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class XuguClusterIT {

    private static final long SPIN_TIMEOUT_MS = 15_000L;
    private static final long SPIN_INTERVAL_MS = 50L;

    /** Standard JobStore lock names (StdJDBCDelegate / JobStoreSupport). */
    private static final String LOCK_STATE_ACCESS = "STATE_ACCESS";
    private static final String LOCK_TRIGGER_ACCESS = "TRIGGER_ACCESS";

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
        RecordingJob.EXECUTIONS.set(0);
    }

    @Test
    void locksRowsUsable_Q_CLU_001() throws Exception {
        // StdRowLockSemaphore inserts lock rows lazily on first acquire:
        // cluster check-in → STATE_ACCESS; store/acquire triggers → TRIGGER_ACCESS.
        final String schedName = "cluster-locks-001";
        Scheduler sched = QuartzSchedulerTestSupport.startFresh(schedName, true);
        try {
            JobDetail job = JobBuilder.newJob(RecordingJob.class)
                    .withIdentity("clu-lock-job", "clu")
                    .build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("clu-lock-trg", "clu")
                    .forJob(job)
                    .startAt(new Date(System.currentTimeMillis() + 60_000L))
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule().withRepeatCount(0))
                    .build();
            // scheduleJob acquires TRIGGER_ACCESS (lockOnInsert); proves QRTZ_LOCKS usable.
            sched.scheduleJob(job, trigger);

            spinUntil(() -> {
                Set<String> names = listLockNames(schedName);
                return names.contains(LOCK_STATE_ACCESS) && names.contains(LOCK_TRIGGER_ACCESS);
            }, "QRTZ_LOCKS missing STATE_ACCESS/TRIGGER_ACCESS after clustered JobStore used locks");

            Set<String> locks = listLockNames(schedName);
            assertTrue(locks.contains(LOCK_STATE_ACCESS),
                    "expected STATE_ACCESS lock row, got " + locks);
            assertTrue(locks.contains(LOCK_TRIGGER_ACCESS),
                    "expected TRIGGER_ACCESS lock row, got " + locks);
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void schedulerStateCheckIn_Q_CLU_002() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("cluster-state-002", true);
        try {
            String instanceId = sched.getSchedulerInstanceId();
            spinUntil(() -> countSchedulerState("cluster-state-002", instanceId) >= 1,
                    "QRTZ_SCHEDULER_STATE missing instance row for " + instanceId);
            assertTrue(countSchedulerState("cluster-state-002", instanceId) >= 1);
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void dualClusteredSchedulersExclusiveFire_Q_CLU_003() throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
        }

        String schedName = "cluster-dual-003";
        Scheduler a = QuartzSchedulerTestSupport.startScheduler(schedName, true);
        // Same instanceName is required for DB cluster SCHED_NAME; unbind so a second
        // StdSchedulerFactory can start another JVM-local instance with AUTO id.
        SchedulerRepository.getInstance().remove(a.getSchedulerName());
        Scheduler b = QuartzSchedulerTestSupport.startScheduler(schedName, true);
        try {
            assertTrue(!a.getSchedulerInstanceId().equals(b.getSchedulerInstanceId()),
                    "AUTO instance ids should differ");

            spinUntil(() -> countSchedulerState(schedName, null) >= 2,
                    "expected both clustered instances to check in");
            assertEquals(2, countSchedulerState(schedName, null),
                    "both schedulers should have QRTZ_SCHEDULER_STATE rows");

            JobDetail job = JobBuilder.newJob(RecordingJob.class)
                    .withIdentity("clu-job-003", "clu")
                    .build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("clu-trg-003", "clu")
                    .forJob(job)
                    .startAt(new Date(System.currentTimeMillis() + 200L))
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule().withRepeatCount(0))
                    .build();
            a.scheduleJob(job, trigger);

            spinUntil(() -> RecordingJob.EXECUTIONS.get() >= 1,
                    "clustered job did not fire within timeout");
            // Exclusive acquire: one-shot should execute exactly once across the cluster.
            Thread.sleep(500L);
            assertEquals(1, RecordingJob.EXECUTIONS.get(),
                    "expected exactly one fire under exclusive cluster acquire");
        } finally {
            try {
                a.shutdown(true);
            } finally {
                b.shutdown(true);
            }
        }
    }

    private static Set<String> listLockNames(String schedName) throws Exception {
        Set<String> names = new HashSet<String>();
        try (Connection c = XuguTestConnection.open();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT LOCK_NAME FROM QRTZ_LOCKS WHERE SCHED_NAME = ?")) {
            ps.setString(1, schedName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String n = rs.getString(1);
                    if (n != null) {
                        names.add(n.toUpperCase(Locale.ROOT));
                    }
                }
            }
        }
        return names;
    }

    /**
     * @param instanceName null to count all instances for the scheduler name
     */
    private static int countSchedulerState(String schedName, String instanceName) throws Exception {
        String sql = instanceName == null
                ? "SELECT COUNT(*) FROM QRTZ_SCHEDULER_STATE WHERE SCHED_NAME = ?"
                : "SELECT COUNT(*) FROM QRTZ_SCHEDULER_STATE WHERE SCHED_NAME = ? AND INSTANCE_NAME = ?";
        try (Connection c = XuguTestConnection.open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, schedName);
            if (instanceName != null) {
                ps.setString(2, instanceName);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void spinUntil(Callable<Boolean> condition, String failureMessage) throws Exception {
        long deadline = System.currentTimeMillis() + SPIN_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            if (Boolean.TRUE.equals(condition.call())) {
                return;
            }
            Thread.sleep(SPIN_INTERVAL_MS);
        }
        fail(failureMessage);
    }
}
