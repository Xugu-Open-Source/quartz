package com.xugu.quartz.it;

import com.xugu.quartz.it.jobs.NoOpJob;
import com.xugu.quartz.it.jobs.RecordingJob;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguJobLifecycleIT {

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
    }

    @Test
    void storeAndRetrieveJob_Q_JOB_001() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-001", false);
        try {
            JobDetail job = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity("j1", "g1")
                    .usingJobData("k", "v")
                    .storeDurably()
                    .build();
            sched.addJob(job, false);
            JobDetail loaded = sched.getJobDetail(JobKey.jobKey("j1", "g1"));
            assertNotNull(loaded);
            assertEquals("v", loaded.getJobDataMap().getString("k"));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void replaceJobDetail_Q_JOB_002() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-002", false);
        try {
            JobKey key = JobKey.jobKey("j2", "g1");
            JobDetail original = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(key)
                    .usingJobData("k", "v1")
                    .storeDurably()
                    .build();
            sched.addJob(original, false);

            JobDetail replacement = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(key)
                    .usingJobData("k", "v2")
                    .storeDurably()
                    .build();
            sched.addJob(replacement, true);

            JobDetail loaded = sched.getJobDetail(key);
            assertNotNull(loaded);
            assertEquals("v2", loaded.getJobDataMap().getString("k"));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void deleteJobCascading_Q_JOB_003() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-003", false);
        try {
            JobKey jobKey = JobKey.jobKey("j3", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t3", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(jobKey)
                    .build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withIntervalInHours(1)
                            .repeatForever())
                    .startNow()
                    .build();
            sched.scheduleJob(job, trigger);

            assertTrue(sched.deleteJob(jobKey));
            assertNull(sched.getJobDetail(jobKey));
            assertNull(sched.getTrigger(triggerKey));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void durableJobWithoutTrigger_Q_JOB_004() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-004", false);
        try {
            JobKey key = JobKey.jobKey("j4", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(key)
                    .storeDurably()
                    .build();
            sched.addJob(job, false);

            JobDetail loaded = sched.getJobDetail(key);
            assertNotNull(loaded);
            assertTrue(loaded.isDurable());
            assertTrue(sched.getTriggersOfJob(key).isEmpty());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void requestsRecoveryFlagPersist_Q_JOB_005() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-005", false);
        try {
            JobKey key = JobKey.jobKey("j5", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(key)
                    .requestRecovery(true)
                    .storeDurably()
                    .build();
            sched.addJob(job, false);

            JobDetail loaded = sched.getJobDetail(key);
            assertNotNull(loaded);
            assertTrue(loaded.requestsRecovery());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void nonconcurrentFlagsPersist_Q_JOB_006() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-006", false);
        try {
            JobKey key = JobKey.jobKey("j6", "g1");
            JobDetail job = JobBuilder.newJob(RecordingJob.class)
                    .withIdentity(key)
                    .storeDurably()
                    .build();
            sched.addJob(job, false);

            JobDetail loaded = sched.getJobDetail(key);
            assertNotNull(loaded);
            // Quartz 2.5.x renamed the (misspelled) JobDetail#isConcurrentExectionDisallowed()
            assertTrue(loaded.isConcurrentExecutionDisallowed());
            assertTrue(loaded.isPersistJobDataAfterExecution());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void jobDataMapBlobRoundTrip_Q_JOB_007() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-007", false);
        try {
            JobKey key = JobKey.jobKey("j7", "g1");
            List<String> payload = new ArrayList<String>(Arrays.asList("a", "b", "c"));
            JobDetail job = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(key)
                    .storeDurably()
                    .build();
            job.getJobDataMap().put("blob", payload);
            sched.addJob(job, false);

            JobDetail loaded = sched.getJobDetail(key);
            assertNotNull(loaded);
            @SuppressWarnings("unchecked")
            List<String> roundTrip = (List<String>) loaded.getJobDataMap().get("blob");
            assertEquals(payload, roundTrip);
            assertFalse(loaded.getJobDataMap().containsKey("missing"));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void usePropertiesStringMapRoundTrip_Q_JOB_008() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle-008", false, true);
        try {
            JobKey key = JobKey.jobKey("j8", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class)
                    .withIdentity(key)
                    .usingJobData("propKey", "propValue")
                    .usingJobData("count", "42")
                    .storeDurably()
                    .build();
            sched.addJob(job, false);

            JobDetail loaded = sched.getJobDetail(key);
            assertNotNull(loaded);
            assertEquals("propValue", loaded.getJobDataMap().getString("propKey"));
            assertEquals("42", loaded.getJobDataMap().getString("count"));
        } finally {
            sched.shutdown(true);
        }
    }
}
