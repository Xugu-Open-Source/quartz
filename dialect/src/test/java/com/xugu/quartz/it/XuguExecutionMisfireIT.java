package com.xugu.quartz.it;

import com.xugu.quartz.it.jobs.RecordingJob;
import com.xugu.quartz.it.jobs.SlowNonConcurrentJob;
import com.xugu.quartz.support.QuartzSchedulerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;

import java.util.Date;
import java.util.Properties;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class XuguExecutionMisfireIT {

    private static final long SPIN_TIMEOUT_MS = 10_000L;
    private static final long SPIN_INTERVAL_MS = 50L;

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
        RecordingJob.EXECUTIONS.set(0);
        SlowNonConcurrentJob.reset();
    }

    @Test
    void jobExecutesNearTerm_Q_EXE_001() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("exe-misfire-001", false);
        try {
            JobDetail job = JobBuilder.newJob(RecordingJob.class)
                    .withIdentity("exe-job-001", "exe")
                    .build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("exe-trg-001", "exe")
                    .forJob(job)
                    .startAt(new Date(System.currentTimeMillis() + 200L))
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule().withRepeatCount(0))
                    .build();
            sched.scheduleJob(job, trigger);

            spinUntil(() -> RecordingJob.EXECUTIONS.get() > 0,
                    "RecordingJob did not execute within timeout");
            assertTrue(RecordingJob.EXECUTIONS.get() > 0);
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void disallowConcurrentRespectsOverlap_Q_EXE_002() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("exe-misfire-002", false);
        try {
            SlowNonConcurrentJob.sleepMs = 800L;
            JobDetail job = JobBuilder.newJob(SlowNonConcurrentJob.class)
                    .withIdentity("exe-job-002", "exe")
                    .build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("exe-trg-002", "exe")
                    .forJob(job)
                    .startNow()
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withIntervalInMilliseconds(200L)
                            .repeatForever())
                    .build();
            sched.scheduleJob(job, trigger);

            spinUntil(() -> SlowNonConcurrentJob.EXECUTIONS.get() >= 2,
                    "SlowNonConcurrentJob did not complete two executions within timeout");
            assertTrue(SlowNonConcurrentJob.MAX_ACTIVE.get() <= 1,
                    "expected no concurrent overlap, maxActive=" + SlowNonConcurrentJob.MAX_ACTIVE.get());
            assertTrue(SlowNonConcurrentJob.EXECUTIONS.get() >= 2);
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void misfireInstructionApplied_Q_MIS_001() throws Exception {
        Properties overrides = new Properties();
        overrides.setProperty("org.quartz.jobStore.misfireThreshold", "100");
        Scheduler sched = QuartzSchedulerTestSupport.createFresh(
                "exe-misfire-003", false, false, overrides);
        try {
            JobKey jobKey = JobKey.jobKey("mis-job-001", "mis");
            TriggerKey triggerKey = TriggerKey.triggerKey("mis-trg-001", "mis");
            JobDetail job = JobBuilder.newJob(RecordingJob.class)
                    .withIdentity(jobKey)
                    .build();
            Date past = new Date(System.currentTimeMillis() - 60_000L);
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(past)
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withRepeatCount(0)
                            .withMisfireHandlingInstructionFireNow())
                    .build();
            sched.scheduleJob(job, trigger);
            sched.start();

            spinUntil(() -> RecordingJob.EXECUTIONS.get() > 0,
                    "misfire FIRE_NOW did not execute job within timeout");

            assertTrue(RecordingJob.EXECUTIONS.get() > 0,
                    "expected FIRE_NOW misfire instruction to execute the missed fire");
            // One-shot FIRE_NOW completes and JobStore deletes the trigger row.
            assertNull(sched.getTrigger(triggerKey),
                    "one-shot trigger should be absent after FIRE_NOW completion");
        } finally {
            sched.shutdown(true);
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
